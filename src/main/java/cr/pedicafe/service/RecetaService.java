package cr.pedicafe.service;

import cr.pedicafe.domain.DetalleReceta;
import cr.pedicafe.domain.Insumo;
import cr.pedicafe.domain.Producto;
import cr.pedicafe.domain.Receta;
import cr.pedicafe.repository.DetalleRecetaRepository;
import cr.pedicafe.repository.InsumoRepository;
import cr.pedicafe.repository.ProductoRepository;
import cr.pedicafe.repository.RecetaRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RecetaService {

    private final RecetaRepository recetaRepository;
    private final DetalleRecetaRepository detalleRepository;
    private final ProductoRepository productoRepository;
    private final InsumoRepository insumoRepository;

    @Transactional(readOnly = true)
    public List<Receta> getRecetas() {
        return recetaRepository.findAllByOrderByProductoNombreAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Receta> getReceta(Integer idReceta) {
        return recetaRepository.findById(idReceta);
    }

    @Transactional(readOnly = true)
    public Optional<Receta> getRecetaActivaPorProducto(Integer idProducto) {
        return recetaRepository.findByProductoIdProductoAndActivoTrue(idProducto);
    }

    @Transactional(readOnly = true)
    public List<DetalleReceta> getDetalles(Integer idReceta) {
        return detalleRepository.findByRecetaIdRecetaOrderByInsumoNombreAsc(idReceta);
    }

    @Transactional
    public void guardar(Receta receta, Integer idProducto) {
        if (receta == null || idProducto == null) {
            throw new IllegalArgumentException("recipe.data.required");
        }

        Optional<Producto> productoOptional = productoRepository.findById(idProducto);
        if (productoOptional.isEmpty()) {
            throw new IllegalArgumentException("recipe.product.notFound");
        }

        if (receta.getIdReceta() == null) {
            Optional<Receta> recetaProducto = recetaRepository
                    .findByProductoIdProducto(idProducto);
            if (recetaProducto.isPresent()) {
                throw new IllegalArgumentException("recipe.product.duplicate");
            }
            receta.setProducto(productoOptional.get());
            receta.setActivo(true);
            recetaRepository.save(receta);
            return;
        }

        Optional<Receta> recetaOptional = getReceta(receta.getIdReceta());
        if (recetaOptional.isEmpty()) {
            throw new IllegalArgumentException("recipe.notFound");
        }

        if (recetaRepository.existsByProductoIdProductoAndIdRecetaNot(
                idProducto, receta.getIdReceta())) {
            throw new IllegalArgumentException("recipe.product.duplicate");
        }

        Receta existente = recetaOptional.get();
        existente.setProducto(productoOptional.get());
        recetaRepository.save(existente);
    }

    @Transactional
    public void cambiarEstado(Integer idReceta) {
        Optional<Receta> recetaOptional = getReceta(idReceta);
        if (recetaOptional.isEmpty()) {
            throw new IllegalArgumentException("recipe.notFound");
        }
        Receta receta = recetaOptional.get();
        receta.setActivo(!receta.isActivo());
        recetaRepository.save(receta);
    }

    @Transactional
    public void agregarIngrediente(Integer idReceta,
                                  Integer idInsumo,
                                  BigDecimal cantidadRequerida) {
        if (idReceta == null || idInsumo == null) {
            throw new IllegalArgumentException("recipe.data.required");
        }
        validarCantidad(cantidadRequerida);

        Optional<Receta> recetaOptional = getReceta(idReceta);
        if (recetaOptional.isEmpty()) {
            throw new IllegalArgumentException("recipe.notFound");
        }
        Optional<Insumo> insumoOptional = insumoRepository.findById(idInsumo);
        if (insumoOptional.isEmpty()) {
            throw new IllegalArgumentException("recipe.ingredient.notFound");
        }
        if (!insumoOptional.get().isActivo()) {
            throw new IllegalArgumentException("recipe.ingredient.inactive");
        }
        if (detalleRepository.existsByRecetaIdRecetaAndInsumoIdInsumo(
                idReceta, idInsumo)) {
            throw new IllegalArgumentException("recipe.ingredient.duplicate");
        }

        DetalleReceta detalle = new DetalleReceta();
        detalle.setReceta(recetaOptional.get());
        detalle.setInsumo(insumoOptional.get());
        detalle.setCantidadRequerida(cantidadRequerida);
        detalleRepository.save(detalle);
    }

    @Transactional
    public void actualizarIngrediente(Integer idReceta,
                                      Integer idDetalleReceta,
                                      BigDecimal cantidadRequerida) {
        if (idReceta == null || idDetalleReceta == null) {
            throw new IllegalArgumentException("recipe.ingredient.notFound");
        }
        validarCantidad(cantidadRequerida);

        Optional<DetalleReceta> detalleOptional = detalleRepository.findById(idDetalleReceta);
        if (detalleOptional.isEmpty()
                || !detalleOptional.get().getReceta().getIdReceta().equals(idReceta)) {
            throw new IllegalArgumentException("recipe.ingredient.notFound");
        }

        DetalleReceta detalle = detalleOptional.get();
        detalle.setCantidadRequerida(cantidadRequerida);
        detalleRepository.save(detalle);
    }

    @Transactional
    public void retirarIngrediente(Integer idReceta, Integer idDetalleReceta) {
        if (idReceta == null || idDetalleReceta == null) {
            throw new IllegalArgumentException("recipe.ingredient.notFound");
        }
        Optional<DetalleReceta> detalleOptional = detalleRepository.findById(idDetalleReceta);
        if (detalleOptional.isEmpty()
                || !detalleOptional.get().getReceta().getIdReceta().equals(idReceta)) {
            throw new IllegalArgumentException("recipe.ingredient.notFound");
        }

        detalleRepository.delete(detalleOptional.get());
        detalleRepository.flush();
    }

    private void validarCantidad(BigDecimal cantidadRequerida) {
        if (cantidadRequerida == null
                || cantidadRequerida.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("recipe.quantity.positive");
        }
        if (cantidadRequerida.scale() > 3) {
            throw new IllegalArgumentException("recipe.quantity.precision");
        }
    }
}

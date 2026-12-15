package cr.pedicafe.service;

import cr.pedicafe.domain.Insumo;
import cr.pedicafe.domain.UnidadMedida;
import cr.pedicafe.repository.InsumoRepository;
import cr.pedicafe.repository.UnidadMedidaRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InsumoService {

    private final InsumoRepository insumoRepository;
    private final UnidadMedidaRepository unidadMedidaRepository;

    @Transactional(readOnly = true)
    public List<Insumo> getInsumos() {
        return insumoRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Insumo> getInsumosActivos() {
        return insumoRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Insumo> getInsumo(Integer idInsumo) {
        return insumoRepository.findById(idInsumo);
    }

    @Transactional
    public void guardar(Insumo insumo, Integer idUnidad) {
        insumo.setNombre(insumo.getNombre().trim());
        if (idUnidad == null) {
            throw new IllegalArgumentException("inventory.unit.required");
        }

        Optional<UnidadMedida> unidadOptional = unidadMedidaRepository
                .findById(idUnidad);
        if (unidadOptional.isEmpty()) {
            throw new IllegalArgumentException("inventory.unit.notFound");
        }
        UnidadMedida unidadSeleccionada = unidadOptional.get();

        if (insumo.getIdInsumo() != null) {
            Optional<Insumo> insumoOptional = getInsumo(insumo.getIdInsumo());
            if (insumoOptional.isEmpty()) {
                throw new IllegalArgumentException("inventory.notFound");
            }

            Insumo existente = insumoOptional.get();
            if (!unidadSeleccionada.getIdUnidad().equals(existente.getUnidad().getIdUnidad())
                    && !"Activo".equals(unidadSeleccionada.getEstado())) {
                throw new IllegalArgumentException("inventory.unit.inactive");
            }
            existente.setNombre(insumo.getNombre());
            existente.setUnidad(unidadSeleccionada);
            existente.setCantidadDisponible(insumo.getCantidadDisponible());
            existente.setStockMinimo(insumo.getStockMinimo());
            insumoRepository.save(existente);
        } else {
            if (!"Activo".equals(unidadSeleccionada.getEstado())) {
                throw new IllegalArgumentException("inventory.unit.inactive");
            }
            insumo.setUnidad(unidadSeleccionada);
            insumoRepository.save(insumo);
        }
    }

    @Transactional
    public void cambiarEstado(Integer idInsumo) {
        Optional<Insumo> insumoOptional = getInsumo(idInsumo);
        if (insumoOptional.isEmpty()) {
            throw new IllegalArgumentException("inventory.notFound");
        }

        Insumo insumo = insumoOptional.get();
        insumo.setActivo(!insumo.isActivo());
        insumoRepository.save(insumo);
    }

    @Transactional
    public void eliminar(Integer idInsumo) {
        if (!insumoRepository.existsById(idInsumo)) {
            throw new IllegalArgumentException("inventory.notFound");
        }

        try {
            insumoRepository.deleteById(idInsumo);
            insumoRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalStateException("inventory.delete.related", exception);
        }
    }
}

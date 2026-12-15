package cr.pedicafe.service;

import cr.pedicafe.domain.Insumo;
import cr.pedicafe.domain.MovimientoInventario;
import cr.pedicafe.domain.Usuario;
import cr.pedicafe.repository.InsumoRepository;
import cr.pedicafe.repository.MovimientoInventarioRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MovimientoInventarioService {

    private final MovimientoInventarioRepository movimientoRepository;
    private final InsumoRepository insumoRepository;

    @Transactional(readOnly = true)
    public List<MovimientoInventario> getMovimientos() {
        return movimientoRepository.findAllByOrderByFechaMovimientoDesc();
    }

    @Transactional
    public void registrar(MovimientoInventario movimiento,
                          Integer idInsumo, Usuario usuario) {
        validarMovimiento(movimiento, idInsumo, usuario);

        Optional<Insumo> insumoOptional = insumoRepository.findById(idInsumo);
        if (insumoOptional.isEmpty()) {
            throw new IllegalArgumentException("movement.ingredient.notFound");
        }

        Insumo insumo = insumoOptional.get();
        if (!insumo.isActivo()
                && !"REVERSO_CANCELACION".equals(movimiento.getTipoMovimiento())) {
            throw new IllegalArgumentException("movement.ingredient.inactive");
        }

        BigDecimal existenciaActual = insumo.getCantidadDisponible();
        BigDecimal cantidad = movimiento.getCantidad();
        BigDecimal existenciaNueva;

        if ("ENTRADA".equals(movimiento.getTipoMovimiento())
                || "REVERSO_CANCELACION".equals(movimiento.getTipoMovimiento())) {
            existenciaNueva = existenciaActual.add(cantidad);
        } else {
            if (existenciaActual.compareTo(cantidad) < 0) {
                throw new IllegalArgumentException("movement.stock.insufficient");
            }
            existenciaNueva = existenciaActual.subtract(cantidad);
        }

        insumo.setCantidadDisponible(existenciaNueva);
        insumoRepository.save(insumo);

        movimiento.setInsumo(insumo);
        movimiento.setUsuario(usuario);
        movimiento.setFechaMovimiento(LocalDateTime.now());
        movimiento.setSentidoAjuste(null);
        movimientoRepository.save(movimiento);
    }

    private void validarMovimiento(MovimientoInventario movimiento,
                                   Integer idInsumo, Usuario usuario) {
        if (movimiento == null || idInsumo == null) {
            throw new IllegalArgumentException("movement.data.required");
        }
        if (movimiento.getCantidad() == null
                || movimiento.getCantidad().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("movement.quantity.positive");
        }
        if (movimiento.getCantidad().scale() > 3) {
            throw new IllegalArgumentException("movement.quantity.precision");
        }

        String tipo = movimiento.getTipoMovimiento();
        if ("ENTRADA".equals(tipo)
                || "CONSUMO".equals(tipo)
                || "REVERSO_CANCELACION".equals(tipo)) {
            return;
        }
        throw new IllegalArgumentException("movement.type.manual.invalid");
    }
}

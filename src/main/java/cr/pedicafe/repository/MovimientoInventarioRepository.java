package cr.pedicafe.repository;

import cr.pedicafe.domain.MovimientoInventario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovimientoInventarioRepository
        extends JpaRepository<MovimientoInventario, Integer> {

    List<MovimientoInventario> findAllByOrderByFechaMovimientoDesc();

    boolean existsByPedido_IdPedidoAndTipoMovimiento(
            Integer idPedido, String tipoMovimiento);

    List<MovimientoInventario> findByPedido_IdPedidoAndTipoMovimientoOrderByFechaMovimientoAsc(
            Integer idPedido, String tipoMovimiento);
}

package cr.pedicafe.repository;

import cr.pedicafe.domain.PedidoHistorialEstado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoHistorialEstadoRepository
        extends JpaRepository<PedidoHistorialEstado, Integer> {

    // Consulta el historial de estados de un pedido,
    // ordenado por fecha y por identificador.
    List<PedidoHistorialEstado>
            findByPedido_IdPedidoOrderByFechaCambioAscIdHistorialAsc(
                    Integer idPedido);
}
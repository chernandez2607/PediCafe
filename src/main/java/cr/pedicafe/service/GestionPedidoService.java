package cr.pedicafe.service;

import cr.pedicafe.domain.DetallePedido;
import cr.pedicafe.domain.Pago;
import cr.pedicafe.domain.Pedido;
import cr.pedicafe.domain.PedidoHistorialEstado;
import cr.pedicafe.domain.Usuario;
import cr.pedicafe.repository.DetallePedidoRepository;
import cr.pedicafe.repository.MovimientoInventarioRepository;
import cr.pedicafe.repository.PagoRepository;
import cr.pedicafe.repository.PedidoHistorialEstadoRepository;
import cr.pedicafe.repository.PedidoRepository;
import cr.pedicafe.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GestionPedidoService {

    private final PedidoRepository pedidos;
    private final DetallePedidoRepository detalles;
    private final UsuarioRepository usuarios;
    private final PagoRepository pagos;
    private final PedidoHistorialEstadoRepository historial;
    private final MovimientoInventarioRepository movimientos;

    // Consulta los pedidos aplicando filtros de búsqueda,
    // estado, tipo de pedido y rango de fechas.
    public Page<PedidoRepository.FilaPedido> buscar(
            String q,
            String estado,
            String tipo,
            LocalDate desde,
            LocalDate hasta,
            Pageable pagina) {

        return pedidos.buscarOperativos(
                q,
                estado,
                tipo,
                desde == null ? null : desde.atStartOfDay(),
                hasta == null ? null : hasta.plusDays(1).atStartOfDay(),
                pagina);
    }

    // Agrupa la información necesaria para mostrar
    // el detalle completo de un pedido.
    public record Detalle(
            Pedido pedido,
            String cliente,
            String registradoPor,
            List<DetallePedido> lineas,
            List<Pago> pagos,
            List<PedidoHistorialEstado> cambios,
            boolean consumo) {
    }

    // Obtiene los productos, pagos, historial de estados
    // y registro de consumo de inventario del pedido.
    public Detalle detalle(Integer id) {

        Pedido p = pedidos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND));

        return new Detalle(
                p,
                nombre(p.getIdUsuarioCliente()),
                nombre(p.getIdUsuarioRegistra()),
                detalles.findByPedidoIdPedidoOrderByIdDetallePedidoAsc(id),
                pagos.findByPedido_IdPedido(id),
                historial.findByPedido_IdPedidoOrderByFechaCambioAscIdHistorialAsc(id),
                movimientos.existsByPedido_IdPedidoAndTipoMovimiento(
                        id, "CONSUMO")
        );
    }

    // Obtiene el nombre del usuario asociado al pedido.
    // Los pedidos presenciales pueden no tener cliente registrado.
    private String nombre(Integer id) {

        return id == null ? null : usuarios.findById(id)
                .map(Usuario::getNombre)
                .orElse("#" + id);
    }
}

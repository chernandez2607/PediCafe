package cr.pedicafe.service;

import cr.pedicafe.domain.DetallePedido;
import cr.pedicafe.domain.DetalleReceta;
import cr.pedicafe.domain.Insumo;
import cr.pedicafe.domain.MovimientoInventario;
import cr.pedicafe.domain.Pedido;
import cr.pedicafe.domain.Receta;
import cr.pedicafe.domain.Usuario;
import cr.pedicafe.repository.DetallePedidoRepository;
import cr.pedicafe.repository.MovimientoInventarioRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventarioPedidoService {

    private final DetallePedidoRepository detallePedidoRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final MovimientoInventarioService movimientoService;
    private final RecetaService recetaService;
    private final UsuarioService usuarioService;

    @Transactional
    public void consumirPedido(Pedido pedido, Integer idUsuarioRegistra) {
        if (pedido == null || pedido.getIdPedido() == null) {
            throw new IllegalArgumentException("inventory.order.required");
        }

        if (movimientoRepository.existsByPedido_IdPedidoAndTipoMovimiento(
                pedido.getIdPedido(), "CONSUMO")
                || movimientoRepository.existsByPedido_IdPedidoAndTipoMovimiento(
                        pedido.getIdPedido(), "REVERSO_CANCELACION")) {
            return;
        }

        List<DetallePedido> detallesPedido = detallePedidoRepository
                .findByPedidoIdPedidoOrderByIdDetallePedidoAsc(pedido.getIdPedido());
        if (detallesPedido.isEmpty()) {
            throw new IllegalArgumentException("inventory.order.empty");
        }

        List<Insumo> insumos = new ArrayList<>();
        List<BigDecimal> cantidades = new ArrayList<>();

        for (DetallePedido detallePedido : detallesPedido) {
            Optional<Receta> recetaOptional = recetaService
                    .getRecetaActivaPorProducto(
                            detallePedido.getProducto().getIdProducto());
            if (recetaOptional.isEmpty()) {
                throw new IllegalArgumentException("inventory.recipe.missing");
            }

            List<DetalleReceta> ingredientes = recetaService
                    .getDetalles(recetaOptional.get().getIdReceta());
            if (ingredientes.isEmpty()) {
                throw new IllegalArgumentException("inventory.recipe.empty");
            }

            BigDecimal cantidadProducto = BigDecimal.valueOf(
                    detallePedido.getCantidad().longValue());
            for (DetalleReceta ingrediente : ingredientes) {
                BigDecimal cantidadNecesaria = ingrediente.getCantidadRequerida()
                        .multiply(cantidadProducto);
                agregarCantidad(insumos, cantidades,
                        ingrediente.getInsumo(), cantidadNecesaria);
            }
        }

        for (int i = 0; i < insumos.size(); i++) {
            if (insumos.get(i).getCantidadDisponible().compareTo(cantidades.get(i)) < 0) {
                throw new IllegalArgumentException("inventory.stock.insufficient");
            }
        }

        Usuario usuario = null;
        if (idUsuarioRegistra != null) {
            Optional<Usuario> usuarioOptional = usuarioService.getUsuario(idUsuarioRegistra);
            if (usuarioOptional.isPresent()) {
                usuario = usuarioOptional.get();
            }
        }

        for (int i = 0; i < insumos.size(); i++) {
            MovimientoInventario movimiento = new MovimientoInventario();
            movimiento.setTipoMovimiento("CONSUMO");
            movimiento.setCantidad(cantidades.get(i));
            movimiento.setObservacion(
                    "Consumo automático por pedido " + pedido.getNumeroPedido());
            movimiento.setPedido(pedido);
            movimientoService.registrar(
                    movimiento, insumos.get(i).getIdInsumo(), usuario);
        }
    }

    @Transactional
    public void reponerInventarioPedido(Pedido pedido, Usuario usuario) {
        if (pedido == null || pedido.getIdPedido() == null) {
            throw new IllegalArgumentException("inventory.order.required");
        }

        if (movimientoRepository.existsByPedido_IdPedidoAndTipoMovimiento(
                pedido.getIdPedido(), "REVERSO_CANCELACION")) {
            return;
        }

        List<MovimientoInventario> consumos = movimientoRepository
                .findByPedido_IdPedidoAndTipoMovimientoOrderByFechaMovimientoAsc(
                        pedido.getIdPedido(), "CONSUMO");
        for (MovimientoInventario consumo : consumos) {
            MovimientoInventario reverso = new MovimientoInventario();
            reverso.setTipoMovimiento("REVERSO_CANCELACION");
            reverso.setCantidad(consumo.getCantidad());
            reverso.setObservacion(
                    "Reposición por cancelación del pedido " + pedido.getNumeroPedido());
            reverso.setPedido(pedido);
            movimientoService.registrar(
                    reverso, consumo.getInsumo().getIdInsumo(), usuario);
        }
    }

    private void agregarCantidad(List<Insumo> insumos,
                                 List<BigDecimal> cantidades,
                                 Insumo insumo,
                                 BigDecimal cantidad) {
        for (int i = 0; i < insumos.size(); i++) {
            if (insumos.get(i).getIdInsumo().equals(insumo.getIdInsumo())) {
                cantidades.set(i, cantidades.get(i).add(cantidad));
                return;
            }
        }
        insumos.add(insumo);
        cantidades.add(cantidad);
    }
}

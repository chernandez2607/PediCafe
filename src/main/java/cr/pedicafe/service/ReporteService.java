package cr.pedicafe.service;

import cr.pedicafe.domain.DetallePedido;
import cr.pedicafe.domain.Pedido;
import cr.pedicafe.domain.ProductoVendido;
import cr.pedicafe.repository.DetallePedidoRepository;
import cr.pedicafe.repository.PedidoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReporteService {

    // Los pedidos cancelados no cuentan en los reportes de ventas
    public static final String ESTADO_EXCLUIDO = "CANCELADO";

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    // Pedidos del rango de fechas (incluye todo el día "hasta"), sin los cancelados
    @Transactional(readOnly = true)
    public List<Pedido> getPedidos(LocalDate desde, LocalDate hasta) {
        return pedidoRepository.findByFechaPedidoBetweenAndEstadoActualNotOrderByFechaPedidoDesc(
                inicioDelDia(desde), finDelDia(hasta), ESTADO_EXCLUIDO);
    }

    // Suma el total de los pedidos recibidos
    public BigDecimal getTotalVendido(List<Pedido> pedidos) {
        BigDecimal total = BigDecimal.ZERO;
        for (Pedido pedido : pedidos) {
            total = total.add(pedido.getTotal());
        }
        return total;
    }

    // Top 5 de productos más vendidos (por cantidad) en el rango de fechas
    @Transactional(readOnly = true)
    public List<ProductoVendido> getTopProductos(LocalDate desde, LocalDate hasta) {
        var detalles = detallePedidoRepository.findByPedidoFechaPedidoBetweenAndPedidoEstadoActualNot(
                inicioDelDia(desde), finDelDia(hasta), ESTADO_EXCLUIDO);

        // Se acumulan las cantidades y montos por producto
        Map<Integer, ProductoVendido> acumulado = new LinkedHashMap<>();
        for (DetallePedido detalle : detalles) {
            Integer idProducto = detalle.getProducto().getIdProducto();
            ProductoVendido vendido = acumulado.get(idProducto);
            if (vendido == null) {
                vendido = new ProductoVendido();
                vendido.setIdProducto(idProducto);
                vendido.setNombre(detalle.getNombreProductoSnapshot());
                acumulado.put(idProducto, vendido);
            }
            vendido.setCantidad(vendido.getCantidad() + detalle.getCantidad());
            vendido.setMonto(vendido.getMonto().add(detalle.getSubtotalLinea()));
        }

        // Se ordena de mayor a menor cantidad vendida y se toman los primeros 5
        List<ProductoVendido> lista = new ArrayList<>(acumulado.values());
        lista.sort((a, b) -> b.getCantidad().compareTo(a.getCantidad()));

        List<ProductoVendido> top = new ArrayList<>();
        for (int i = 0; i < lista.size() && i < 5; i++) {
            top.add(lista.get(i));
        }
        return top;
    }

    private LocalDateTime inicioDelDia(LocalDate fecha) {
        return fecha.atStartOfDay();
    }

    private LocalDateTime finDelDia(LocalDate fecha) {
        return fecha.atTime(23, 59, 59);
    }
}

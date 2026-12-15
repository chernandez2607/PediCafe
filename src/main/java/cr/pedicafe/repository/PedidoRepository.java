package cr.pedicafe.repository;

import cr.pedicafe.domain.Pedido;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository
        extends JpaRepository<Pedido, Integer> {

    // Información necesaria para el panel de gestión de pedidos.
    interface FilaPedido {

        Pedido getPedido();

        String getCliente();

        String getPago();
    }

    // Consulta general de pedidos con búsqueda y filtros.
    @Query("""
        select p as pedido, u.nombre as cliente, a.estadoPago as pago
        from Pedido p
        left join Usuario u on u.idUsuario = p.idUsuarioCliente
        left join Pago a on a.pedido = p
        where (a.idPago is null or a.idPago = (
            select max(b.idPago) from Pago b where b.pedido = p))
          and (:estado = '' or p.estadoActual = :estado)
          and (:tipo = '' or p.tipoPedido = :tipo)
          and (:desde is null or p.fechaPedido >= :desde)
          and (:hasta is null or p.fechaPedido < :hasta)
          and (:q = '' or locate(lower(:q), lower(p.numeroPedido)) > 0
               or locate(lower(:q), lower(p.codigoRetiro)) > 0
               or locate(lower(:q), lower(u.nombre)) > 0)
        order by p.fechaPedido desc, p.idPedido desc
        """)
    Page<FilaPedido> buscarOperativos(
            @Param("q") String q,
            @Param("estado") String estado,
            @Param("tipo") String tipo,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            Pageable pagina);

    // Evita que dos usuarios actualicen simultáneamente
    // el estado de un mismo pedido.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.idPedido = :id")
    Optional<Pedido> paraActualizar(@Param("id") Integer id);

    // Consulta de pedidos según su estado.
    List<Pedido> findByEstadoActualInOrderByFechaPedidoAsc(
            List<String> estados);

    // Historial de pedidos del cliente.
    List<Pedido> findByIdUsuarioClienteOrderByFechaPedidoDesc(
            Integer idUsuarioCliente);

    // Consulta de un pedido perteneciente al cliente.
    Optional<Pedido> findByIdPedidoAndIdUsuarioCliente(
            Integer idPedido,
            Integer idUsuarioCliente);

    // Reportes: pedidos de un rango de fechas excluyendo un estado (CANCELADO)
    List<Pedido> findByFechaPedidoBetweenAndEstadoActualNotOrderByFechaPedidoDesc(
            LocalDateTime desde,
            LocalDateTime hasta,
            String estado);

    boolean existsByNumeroPedido(String numeroPedido);

    boolean existsByCodigoRetiro(String codigoRetiro);

    Optional<Pedido> findByCodigoRetiro(String codigoRetiro);

    // Obtiene el identificador del cliente autenticado.
    @Query(value = """
            SELECT u.idUsuario
            FROM usuario u
            JOIN rol r ON r.idRol = u.idRol
            WHERE u.correo = :correo
              AND u.activo = TRUE
              AND UPPER(r.nombre) = 'CLIENTE'
            """, nativeQuery = true)
    Optional<Integer> findIdClienteActivoPorCorreo(
            @Param("correo") String correo);
}
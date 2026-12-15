package cr.pedicafe.domain;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Clase de apoyo para el reporte Top 5 de productos más vendidos.
// No es una entidad: no se guarda en la base de datos.
@Getter
@Setter
@NoArgsConstructor
public class ProductoVendido {

    private Integer idProducto;
    private String nombre;
    private Integer cantidad = 0;
    private BigDecimal monto = BigDecimal.ZERO;
}

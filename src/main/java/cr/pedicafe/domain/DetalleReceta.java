package cr.pedicafe.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "detalleReceta")
@Getter
@Setter
@NoArgsConstructor
public class DetalleReceta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idDetalleReceta")
    private Integer idDetalleReceta;

    @ManyToOne
    @JoinColumn(name = "idReceta", nullable = false)
    private Receta receta;

    @ManyToOne
    @JoinColumn(name = "idInsumo", nullable = false)
    private Insumo insumo;

    @NotNull(message = "{validation.recipe.quantity.required}")
    @DecimalMin(value = "0.001", message = "{validation.recipe.quantity.positive}")
    @Column(name = "cantidadRequerida", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadRequerida;
}

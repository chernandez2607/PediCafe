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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "insumo")
@Getter
@Setter
@NoArgsConstructor
public class Insumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idInsumo")
    private Integer idInsumo;

    @NotBlank(message = "{validation.inventory.name.required}")
    @Size(max = 100, message = "{validation.inventory.name.size}")
    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "idUnidad", nullable = false)
    private UnidadMedida unidad;

    @NotNull(message = "{validation.inventory.quantity.required}")
    @DecimalMin(value = "0.000", message = "{validation.inventory.quantity.minimum}")
    @Column(name = "cantidadDisponible", nullable = false, precision = 12, scale = 3)
    private BigDecimal cantidadDisponible = BigDecimal.ZERO;

    @NotNull(message = "{validation.inventory.minimum.required}")
    @DecimalMin(value = "0.000", message = "{validation.inventory.minimum.minimum}")
    @Column(name = "stockMinimo", nullable = false, precision = 12, scale = 3)
    private BigDecimal stockMinimo = BigDecimal.ZERO;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;
}

package cr.pedicafe.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "unidad_medida")
@Getter
@Setter
@NoArgsConstructor
public class UnidadMedida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_unidad")
    private Integer idUnidad;

    @NotBlank(message = "{validation.unit.name.required}")
    @Size(max = 50, message = "{validation.unit.name.size}")
    @Column(name = "nombre", nullable = false, unique = true, length = 50)
    private String nombre;

    @NotBlank(message = "{validation.unit.abbreviation.required}")
    @Size(max = 10, message = "{validation.unit.abbreviation.size}")
    @Column(name = "abreviatura", nullable = false, unique = true, length = 10)
    private String abreviatura;

    @NotBlank(message = "{validation.unit.status.required}")
    @Size(max = 20, message = "{validation.unit.status.size}")
    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "Activo";
}

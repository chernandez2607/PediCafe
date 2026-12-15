package cr.pedicafe.repository;

import cr.pedicafe.domain.UnidadMedida;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UnidadMedidaRepository extends JpaRepository<UnidadMedida, Integer> {

    List<UnidadMedida> findAllByOrderByNombreAsc();

    List<UnidadMedida> findByEstadoOrderByNombreAsc(String estado);

    Optional<UnidadMedida> findByNombre(String nombre);

    Optional<UnidadMedida> findByAbreviatura(String abreviatura);
}

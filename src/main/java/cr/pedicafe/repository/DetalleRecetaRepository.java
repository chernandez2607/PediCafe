package cr.pedicafe.repository;

import cr.pedicafe.domain.DetalleReceta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetalleRecetaRepository extends JpaRepository<DetalleReceta, Integer> {

    List<DetalleReceta> findByRecetaIdRecetaOrderByInsumoNombreAsc(Integer idReceta);

    boolean existsByRecetaIdRecetaAndInsumoIdInsumo(Integer idReceta, Integer idInsumo);
}

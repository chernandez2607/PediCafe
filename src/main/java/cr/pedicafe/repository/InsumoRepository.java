package cr.pedicafe.repository;

import cr.pedicafe.domain.Insumo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InsumoRepository extends JpaRepository<Insumo, Integer> {

    List<Insumo> findAllByOrderByNombreAsc();

    List<Insumo> findByActivoTrueOrderByNombreAsc();
}

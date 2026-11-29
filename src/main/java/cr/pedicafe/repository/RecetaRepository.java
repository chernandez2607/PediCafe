package cr.pedicafe.repository;

import cr.pedicafe.domain.Receta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecetaRepository extends JpaRepository<Receta, Integer> {

    List<Receta> findAllByOrderByProductoNombreAsc();

    Optional<Receta> findByProductoIdProducto(Integer idProducto);

    Optional<Receta> findByProductoIdProductoAndActivoTrue(Integer idProducto);

    boolean existsByProductoIdProductoAndIdRecetaNot(Integer idProducto, Integer idReceta);
}

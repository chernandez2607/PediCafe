package cr.pedicafe.service;

import cr.pedicafe.domain.UnidadMedida;
import cr.pedicafe.repository.UnidadMedidaRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UnidadMedidaService {

    private static final String ACTIVA = "Activo";
    private static final String INACTIVA = "Inactivo";

    private final UnidadMedidaRepository unidadMedidaRepository;

    @Transactional(readOnly = true)
    public List<UnidadMedida> getUnidades() {
        return unidadMedidaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<UnidadMedida> getUnidadesActivas() {
        return unidadMedidaRepository.findByEstadoOrderByNombreAsc(ACTIVA);
    }

    @Transactional(readOnly = true)
    public Optional<UnidadMedida> getUnidad(Integer idUnidad) {
        return unidadMedidaRepository.findById(idUnidad);
    }

    @Transactional
    public void guardar(UnidadMedida unidadMedida) {
        unidadMedida.setNombre(unidadMedida.getNombre().trim());
        unidadMedida.setAbreviatura(unidadMedida.getAbreviatura().trim());
        validarNombreDisponible(unidadMedida);
        validarAbreviaturaDisponible(unidadMedida);

        if (unidadMedida.getIdUnidad() != null) {
            Optional<UnidadMedida> unidadExistente = getUnidad(unidadMedida.getIdUnidad());
            if (unidadExistente.isEmpty()) {
                throw new IllegalArgumentException("unit.notFound");
            }

            UnidadMedida existente = unidadExistente.get();
            existente.setNombre(unidadMedida.getNombre());
            existente.setAbreviatura(unidadMedida.getAbreviatura());
            unidadMedidaRepository.save(existente);
        } else {
            unidadMedida.setEstado(ACTIVA);
            unidadMedidaRepository.save(unidadMedida);
        }
    }

    @Transactional
    public void activar(Integer idUnidad) {
        Optional<UnidadMedida> unidadOptional = getUnidad(idUnidad);
        if (unidadOptional.isEmpty()) {
            throw new IllegalArgumentException("unit.notFound");
        }

        UnidadMedida unidadMedida = unidadOptional.get();
        unidadMedida.setEstado(ACTIVA);
        unidadMedidaRepository.save(unidadMedida);
    }

    @Transactional
    public void desactivar(Integer idUnidad) {
        Optional<UnidadMedida> unidadOptional = getUnidad(idUnidad);
        if (unidadOptional.isEmpty()) {
            throw new IllegalArgumentException("unit.notFound");
        }

        UnidadMedida unidadMedida = unidadOptional.get();
        unidadMedida.setEstado(INACTIVA);
        unidadMedidaRepository.save(unidadMedida);
    }

    private void validarNombreDisponible(UnidadMedida unidadMedida) {
        Optional<UnidadMedida> unidadConNombre = unidadMedidaRepository.findByNombre(unidadMedida.getNombre());
        if (unidadConNombre.isPresent()
                && !unidadConNombre.get().getIdUnidad().equals(unidadMedida.getIdUnidad())) {
            throw new IllegalArgumentException("unit.name.duplicate");
        }
    }

    private void validarAbreviaturaDisponible(UnidadMedida unidadMedida) {
        Optional<UnidadMedida> unidadConAbreviatura = unidadMedidaRepository
                .findByAbreviatura(unidadMedida.getAbreviatura());
        if (unidadConAbreviatura.isPresent()
                && !unidadConAbreviatura.get().getIdUnidad().equals(unidadMedida.getIdUnidad())) {
            throw new IllegalArgumentException("unit.abbreviation.duplicate");
        }
    }
}

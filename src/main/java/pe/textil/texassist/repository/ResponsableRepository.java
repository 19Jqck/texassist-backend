package pe.textil.texassist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.textil.texassist.model.Responsable;
import pe.textil.texassist.model.TipoIncidencia;
import java.util.List;
import java.util.Optional;

public interface ResponsableRepository extends JpaRepository<Responsable, Long> {
    Optional<Responsable> findByAreaCodigoAndTipoIncidencia(String areaCodigo, TipoIncidencia tipo);
    List<Responsable> findAllByOrderByAreaOrdenAscTipoIncidenciaAsc();
}

package pe.textil.texassist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.textil.texassist.model.EstadoIncidencia;
import pe.textil.texassist.model.Incidencia;
import java.time.LocalDateTime;
import java.util.List;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    List<Incidencia> findAllByOrderByCreadaEnDesc();
    List<Incidencia> findByAreaIdOrderByCreadaEnDesc(Long areaId);
    List<Incidencia> findByReportadoPorIdOrderByCreadaEnDesc(Long usuarioId);
    long countByEstadoNot(EstadoIncidencia estado);
    long countByAreaIdAndEstadoNot(Long areaId, EstadoIncidencia estado);
    long countByCreadaEnAfter(LocalDateTime desde);
    List<Incidencia> findByEstadoNotAndPedidoCodigoIn(EstadoIncidencia estado, java.util.Collection<String> codigos);
}

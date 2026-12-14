package pe.textil.texassist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.textil.texassist.model.Consulta;
import java.time.LocalDateTime;
import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    List<Consulta> findTop50ByRespondidaFalseOrderByCreadaEnDesc();
    List<Consulta> findTop50ByRespondidaFalseAndUsuarioAreaIdOrderByCreadaEnDesc(Long areaId);
    long countByCreadaEnAfter(LocalDateTime desde);
    long countByCreadaEnAfterAndRespondidaTrue(LocalDateTime desde);
    long countByUsuarioIdAndCreadaEnAfter(Long usuarioId, LocalDateTime desde);
}

package pe.textil.texassist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.textil.texassist.model.ProcedimientoVersion;

import java.util.List;

public interface ProcedimientoVersionRepository extends JpaRepository<ProcedimientoVersion, Long> {
    List<ProcedimientoVersion> findByProcedimientoIdOrderByEditadoEnDesc(Long procedimientoId);
}

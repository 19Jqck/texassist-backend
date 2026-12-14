package pe.textil.texassist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.textil.texassist.model.Procedimiento;

public interface ProcedimientoRepository extends JpaRepository<Procedimiento, Long> {
}

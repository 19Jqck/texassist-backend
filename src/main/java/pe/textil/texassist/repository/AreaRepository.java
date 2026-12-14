package pe.textil.texassist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.textil.texassist.model.Area;
import java.util.List;
import java.util.Optional;

public interface AreaRepository extends JpaRepository<Area, Long> {
    Optional<Area> findByCodigo(String codigo);
    List<Area> findAllByOrderByOrdenAsc();
}

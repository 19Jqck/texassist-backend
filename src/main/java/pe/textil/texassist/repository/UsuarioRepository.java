package pe.textil.texassist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.textil.texassist.model.Usuario;
import pe.textil.texassist.model.Rol;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
    List<Usuario> findByRolAndAreaCodigoAndActivoTrue(Rol rol, String areaCodigo);
}

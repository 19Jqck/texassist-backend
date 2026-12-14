package pe.textil.texassist.service;

import org.springframework.stereotype.Service;
import pe.textil.texassist.model.Procedimiento;
import pe.textil.texassist.model.Rol;
import pe.textil.texassist.security.UsuarioAutenticado;

/**
 * Reglas de visibilidad por perfil (RNF02: no mostrar datos fuera del perfil autorizado).
 * Centralizadas en un solo lugar para que el asistente y las pantallas apliquen lo mismo.
 */
@Service
public class AccesoService {

    /**
     * OPERARIO y SUPERVISOR: procedimientos generales y de SU area (el supervisor ademas ve los de supervision).
     * PLANEAMIENTO: todos, porque dirige la ruta productiva de toda la planta.
     */
    public boolean puedeVer(UsuarioAutenticado u, Procedimiento p) {
        if (!u.rol().alcanza(p.getRolMinimo())) return false;
        if (u.rol() == Rol.PLANEAMIENTO) return true;
        return p.getArea() == null || p.getArea().getCodigo().equals(u.areaCodigo());
    }

    public String nombreRol(Rol rol) {
        return switch (rol) {
            case OPERARIO -> "Operario";
            case SUPERVISOR -> "Supervisor";
            case PLANEAMIENTO -> "Planeamiento";
        };
    }
}

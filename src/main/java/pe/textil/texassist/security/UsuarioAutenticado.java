package pe.textil.texassist.security;

import pe.textil.texassist.model.Rol;

/** Datos del usuario autenticado tomados del JWT (sin consultar la BD en cada peticion). */
public record UsuarioAutenticado(Long id, String username, String nombre, Rol rol, String areaCodigo) {
    public boolean esOperario() { return rol == Rol.OPERARIO; }
    public boolean esSupervisor() { return rol == Rol.SUPERVISOR; }
    public boolean esPlaneamiento() { return rol == Rol.PLANEAMIENTO; }
}

package pe.textil.texassist.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import pe.textil.texassist.exception.ApiException;

public final class SecurityUtils {
    private SecurityUtils() {}

    public static UsuarioAutenticado usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UsuarioAutenticado u) {
            return u;
        }
        throw ApiException.noAutorizado("Sesión no válida.");
    }
}

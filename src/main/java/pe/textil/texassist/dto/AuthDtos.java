package pe.textil.texassist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank(message = "Ingresa tu usuario.") @Size(max = 40, message = "Usuario demasiado largo.") String username,
            @NotBlank(message = "Ingresa tu contraseña.") @Size(max = 72, message = "Contraseña demasiado larga.") String password) {}

    public record RefreshRequest(@NotBlank(message = "Token requerido.") @Size(max = 200) String refreshToken) {}

    public record UsuarioDto(Long id, String username, String nombre, String rol, String areaCodigo, String areaNombre) {}

    public record TokenResponse(String accessToken, String refreshToken, long expiresIn, UsuarioDto usuario) {}
}

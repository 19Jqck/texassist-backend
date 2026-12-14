package pe.textil.texassist.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import pe.textil.texassist.config.AppProperties;
import pe.textil.texassist.model.Rol;
import pe.textil.texassist.model.Usuario;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    private static final String ISSUER = "texassist";
    private final SecretKey key;
    private final long accessMinutes;

    public JwtService(AppProperties props) {
        String secret = props.jwt().secret();
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres.");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessMinutes = props.jwt().accessMinutes();
    }

    public long getAccessSeconds() { return accessMinutes * 60; }

    public String generarAccessToken(Usuario u) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .issuer(ISSUER)
                .subject(u.getUsername())
                .claim("uid", u.getId())
                .claim("rol", u.getRol().name())
                .claim("area", u.getArea() != null ? u.getArea().getCodigo() : null)
                .claim("nombre", u.getNombreCompleto())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(accessMinutes, ChronoUnit.MINUTES)))
                .signWith(key)
                .compact();
    }

    /** Devuelve el usuario si el token es valido (firma, emisor y expiracion); vacio en otro caso. */
    public Optional<UsuarioAutenticado> validar(String token) {
        try {
            Claims c = Jwts.parser().verifyWith(key).requireIssuer(ISSUER).build()
                    .parseSignedClaims(token).getPayload();
            return Optional.of(new UsuarioAutenticado(
                    c.get("uid", Number.class).longValue(),
                    c.getSubject(),
                    c.get("nombre", String.class),
                    Rol.valueOf(c.get("rol", String.class)),
                    c.get("area", String.class)));
        } catch (JwtException | IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }
    }
}

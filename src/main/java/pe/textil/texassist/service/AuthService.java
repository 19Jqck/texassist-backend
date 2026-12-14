package pe.textil.texassist.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.textil.texassist.config.AppProperties;
import pe.textil.texassist.dto.AuthDtos;
import pe.textil.texassist.exception.ApiException;
import pe.textil.texassist.model.RefreshToken;
import pe.textil.texassist.model.Usuario;
import pe.textil.texassist.repository.RefreshTokenRepository;
import pe.textil.texassist.repository.UsuarioRepository;
import pe.textil.texassist.security.JwtService;
import pe.textil.texassist.security.LoginRateLimiter;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthService {

    private static final String CREDENCIALES_INVALIDAS = "Usuario o contraseña incorrectos.";
    // Hash ficticio para que el tiempo de respuesta sea igual exista o no el usuario
    private static final String HASH_FICTICIO = "$2a$10$mQyJjVgi6CgC7mq1jjo4yebDd8XCgcl9eY.K9j8GPOI.GQ5bHMINW";

    private final UsuarioRepository usuarios;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final LoginRateLimiter rateLimiter;
    private final AppProperties props;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UsuarioRepository usuarios, RefreshTokenRepository refreshTokens, PasswordEncoder encoder,
                       JwtService jwt, LoginRateLimiter rateLimiter, AppProperties props) {
        this.usuarios = usuarios;
        this.refreshTokens = refreshTokens;
        this.encoder = encoder;
        this.jwt = jwt;
        this.rateLimiter = rateLimiter;
        this.props = props;
    }

    @Transactional(noRollbackFor = ApiException.class)
    public AuthDtos.TokenResponse login(AuthDtos.LoginRequest req, String ip) {
        if (!rateLimiter.permitir(ip)) {
            throw ApiException.demasiadas("Demasiados intentos. Espera un minuto e inténtalo de nuevo.");
        }
        Usuario u = usuarios.findByUsername(req.username().trim().toLowerCase()).orElse(null);
        if (u == null || !u.isActivo()) {
            encoder.matches(req.password(), HASH_FICTICIO);
            throw ApiException.noAutorizado(CREDENCIALES_INVALIDAS);
        }
        LocalDateTime ahora = LocalDateTime.now();
        if (u.estaBloqueado(ahora)) {
            throw new ApiException(HttpStatus.LOCKED,
                    "Cuenta bloqueada temporalmente por intentos fallidos. Intenta en unos minutos.");
        }
        if (!encoder.matches(req.password(), u.getPasswordHash())) {
            int intentos = u.getIntentosFallidos() + 1;
            if (intentos >= props.login().maxIntentos()) {
                u.setBloqueadoHasta(ahora.plusMinutes(props.login().bloqueoMinutos()));
                u.setIntentosFallidos(0);
            } else {
                u.setIntentosFallidos(intentos);
            }
            usuarios.save(u);
            throw ApiException.noAutorizado(CREDENCIALES_INVALIDAS);
        }
        u.setIntentosFallidos(0);
        u.setBloqueadoHasta(null);
        usuarios.save(u);
        return emitirTokens(u);
    }

    /** Rotacion: cada refresh token sirve UNA vez. Si se reutiliza uno revocado, se cierran todas las sesiones. */
    @Transactional(noRollbackFor = ApiException.class)
    public AuthDtos.TokenResponse refresh(String refreshToken) {
        RefreshToken rt = refreshTokens.findByTokenHash(sha256(refreshToken))
                .orElseThrow(() -> ApiException.noAutorizado("Sesión expirada. Inicia sesión nuevamente."));
        if (rt.isRevocado()) {
            refreshTokens.revocarTodosDelUsuario(rt.getUsuario().getId());
            throw ApiException.noAutorizado("Sesión expirada. Inicia sesión nuevamente.");
        }
        if (rt.getExpiraEn().isBefore(LocalDateTime.now()) || !rt.getUsuario().isActivo()) {
            rt.setRevocado(true);
            throw ApiException.noAutorizado("Sesión expirada. Inicia sesión nuevamente.");
        }
        rt.setRevocado(true);
        return emitirTokens(rt.getUsuario());
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokens.findByTokenHash(sha256(refreshToken)).ifPresent(rt -> rt.setRevocado(true));
    }

    public AuthDtos.UsuarioDto perfil(Long usuarioId) {
        return usuarios.findById(usuarioId).map(Mapper::usuario)
                .orElseThrow(() -> ApiException.noAutorizado("Sesión no válida."));
    }

    private AuthDtos.TokenResponse emitirTokens(Usuario u) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokens.save(new RefreshToken(sha256(refresh), u,
                LocalDateTime.now().plusHours(props.jwt().refreshHours())));
        return new AuthDtos.TokenResponse(jwt.generarAccessToken(u), refresh, jwt.getAccessSeconds(),
                Mapper.usuario(u));
    }

    static String sha256(String valor) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

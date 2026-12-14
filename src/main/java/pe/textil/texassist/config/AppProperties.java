package pe.textil.texassist.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuracion tipada de la aplicacion (prefijo "app" en application.properties). */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Cors cors, Login login, Asistente asistente, Nlp nlp) {

    public record Jwt(String secret, long accessMinutes, long refreshHours) {}

    public record Cors(String allowedOrigin) {}

    public record Login(int maxIntentos, long bloqueoMinutos) {}

    public record Asistente(int maxConsultasPorMinuto) {}

    public record Nlp(String url, String apiKey, int timeoutMs, double umbralRespuesta, double umbralSugerencia) {}
}

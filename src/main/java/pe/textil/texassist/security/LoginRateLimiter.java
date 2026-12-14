package pe.textil.texassist.security;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Limite de intentos de login por IP (ventana de 1 minuto) contra fuerza bruta. */
@Component
public class LoginRateLimiter {

    private static final int MAX_POR_MINUTO = 10;
    private final Map<String, Ventana> ventanas = new ConcurrentHashMap<>();

    public boolean permitir(String ip) {
        long minutoActual = Instant.now().getEpochSecond() / 60;
        Ventana v = ventanas.compute(ip, (k, actual) ->
                (actual == null || actual.minuto != minutoActual) ? new Ventana(minutoActual, 1)
                        : new Ventana(minutoActual, actual.conteo + 1));
        if (ventanas.size() > 10_000) ventanas.clear(); // evita crecimiento ilimitado de memoria
        return v.conteo <= MAX_POR_MINUTO;
    }

    private record Ventana(long minuto, int conteo) {}
}

package pe.textil.texassist.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(int status, String mensaje, Map<String, String> errores, LocalDateTime timestamp) {
    public static ErrorResponse of(int status, String mensaje) {
        return new ErrorResponse(status, mensaje, Map.of(), LocalDateTime.now());
    }
}

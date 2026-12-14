package pe.textil.texassist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class AsistenteDtos {
    private AsistenteDtos() {}

    public record ConsultaRequest(
            @NotBlank(message = "Escribe tu pregunta.")
            @Size(min = 2, max = 500, message = "La pregunta debe tener entre 2 y 500 caracteres.") String pregunta) {}

    /** RF04: de donde sale la respuesta y que version / fecha tiene. */
    public record Fuente(String nombre, String version, String fecha) {}

    /**
     * Respuesta del asistente.
     * tipo: PROCEDIMIENTO | PEDIDO | RESPONSABLE | ACLARACION | SIN_RESPUESTA | RESTRINGIDO | AYUDA
     */
    public record Respuesta(
            String tipo,
            String mensaje,
            Double confianza,
            Fuente fuente,
            ProcedimientoDto procedimiento,
            PedidoDtos.PedidoVista pedido,
            ResponsableDto responsable,
            List<String> sugerencias,
            boolean puedeReportarIncidencia,
            String areaCodigo,
            String tipoIncidencia,
            String modo,
            String aviso) {}

    public record ProcedimientoDto(Long id, String codigo, String titulo, String areaCodigo, String areaNombre,
                                   String categoria, List<String> pasos, String version, String fechaVigencia,
                                   String fuente, String rolMinimo, String palabrasClave) {}

    public record ResponsableDto(String areaNombre, String tipoIncidencia, String tipoEtiqueta, String cargo,
                                 String nombre, String contacto, String turno, String escalamiento,
                                 String version, String fechaVigencia) {}

    /** Alta de un procedimiento documentado desde TexAssist (por ejemplo, al resolver un vacio). */
    public record CrearProcedimientoRequest(
            @NotBlank(message = "Escribe el título.") @Size(min = 5, max = 150, message = "El título debe tener entre 5 y 150 caracteres.") String titulo,
            @Pattern(regexp = "^$|[A-Z]{3}", message = "Área inválida.") String areaCodigo,
            @NotBlank(message = "Selecciona la categoría.")
            @Pattern(regexp = "PROCESO|DESVIACION_PROCESO|FALLA_MAQUINA|CALIDAD|SEGURIDAD|MATERIAL|GENERAL", message = "Categoría inválida.") String categoria,
            @NotEmpty(message = "Agrega al menos un paso.") @Size(max = 15, message = "Máximo 15 pasos.")
            List<@NotBlank @Size(min = 3, max = 300, message = "Cada paso debe tener entre 3 y 300 caracteres.") String> pasos,
            @Size(max = 400, message = "Máximo 400 caracteres de palabras clave.") String palabrasClave,
            @NotNull(message = "Indica quién puede verlo.") pe.textil.texassist.model.Rol rolMinimo,
            Long consultaId) {}

    public record EditarProcedimientoRequest(
            @NotBlank(message = "Escribe el título.") @Size(min = 5, max = 150, message = "El título debe tener entre 5 y 150 caracteres.") String titulo,
            @NotEmpty(message = "Agrega al menos un paso.") @Size(max = 15, message = "Máximo 15 pasos.")
            List<@NotBlank @Size(min = 3, max = 300, message = "Cada paso debe tener entre 3 y 300 caracteres.") String> pasos,
            @Size(max = 400, message = "Máximo 400 caracteres de palabras clave.") String palabrasClave,
            @NotBlank(message = "Explica qué cambió y por qué.") @Size(min = 10, max = 300, message = "El motivo debe tener entre 10 y 300 caracteres.") String motivoCambio) {}

    public record VersionDto(String version, String titulo, List<String> pasos, String vigenteDesde, String reemplazadaPor,
                             String motivoCambio, String editadoPor, String editadoEn) {}
}

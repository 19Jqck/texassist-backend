package pe.textil.texassist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pe.textil.texassist.model.EstadoIncidencia;
import pe.textil.texassist.model.TipoIncidencia;

public final class IncidenciaDtos {
    private IncidenciaDtos() {}

    public record CrearRequest(
            @NotBlank(message = "Selecciona el área.") @Pattern(regexp = "[A-Z]{3}", message = "Área inválida.") String areaCodigo,
            @NotNull(message = "Selecciona el tipo de incidencia.") TipoIncidencia tipo,
            @NotBlank(message = "Describe lo que ocurre.")
            @Size(min = 10, max = 500, message = "La descripción debe tener entre 10 y 500 caracteres.") String descripcion,
            @Pattern(regexp = "^$|[A-Za-z0-9-]{1,10}", message = "Código de pedido inválido.") String pedidoCodigo) {}

    public record CambiarEstadoRequest(
            @NotNull(message = "Indica el nuevo estado.") EstadoIncidencia estado,
            @Size(max = 500, message = "La observación admite hasta 500 caracteres.") String observacion) {}

    public record IncidenciaDto(Long id, String codigo, String areaCodigo, String areaNombre, String tipo,
                                String tipoEtiqueta, String descripcion, String pedidoCodigo, String reportadoPor,
                                String responsableCargo, String responsableNombre, String responsableContacto,
                                String estado, String creadaEn, String atendidaPor, String atendidaEn,
                                String observacion) {}
}

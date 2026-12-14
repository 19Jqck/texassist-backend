package pe.textil.texassist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class PanelDtos {
    private PanelDtos() {}

    public record ConsultaSinRespuesta(Long id, String pregunta, String usuario, String area, Double confianza,
                                       String derivadaA, String creadaEn) {}

    public record Resumen(long consultasHoy, long respondidasHoy, int tasaRespuesta, long incidenciasAbiertas,
                          long pedidosActivos, long pedidosEnRiesgo, boolean motorIaDisponible,
                          List<ConsultaSinRespuesta> ultimosVacios) {}

    public record Catalogo(List<Item> areas, List<Item> tiposIncidencia) {}

    public record Item(String codigo, String nombre) {}

    public record NotificacionDto(Long id, String tipo, String titulo, String detalle, String enlace, boolean leida,
                                  String creadaEn) {}

    public record Bandeja(long noLeidas, List<NotificacionDto> notificaciones) {}

    public record DescartarRequest(
            @NotBlank(message = "Indica el motivo.") @Size(min = 3, max = 200, message = "Entre 3 y 200 caracteres.") String motivo) {}
}

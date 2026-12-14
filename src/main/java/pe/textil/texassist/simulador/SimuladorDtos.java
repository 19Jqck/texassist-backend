package pe.textil.texassist.simulador;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

/** Peticiones del Simulador del MES (solo demostracion). */
public final class SimuladorDtos {
    private SimuladorDtos() {}

    public record NuevoPedido(
            @NotBlank(message = "Escribe el código.") @Pattern(regexp = "\\d{4,6}", message = "El código debe tener de 4 a 6 dígitos.") String codigo,
            @NotBlank(message = "Escribe el cliente.") @Size(min = 3, max = 80, message = "El cliente debe tener entre 3 y 80 caracteres.") String cliente,
            @NotBlank(message = "Escribe el producto.") @Size(min = 3, max = 100, message = "El producto debe tener entre 3 y 100 caracteres.") String producto,
            @NotNull(message = "Indica la cantidad.") @Min(value = 1, message = "La cantidad mínima es 1.") @Max(value = 100000, message = "La cantidad máxima es 100000.") Integer cantidad,
            @NotNull(message = "Indica la fecha de entrega.") @FutureOrPresent(message = "La fecha de entrega no puede estar en el pasado.") LocalDate fechaEntrega,
            @NotBlank(message = "Indica la prioridad.") @Pattern(regexp = "ALTA|MEDIA|BAJA", message = "Prioridad inválida.") String prioridad) {}

    public record Avance(
            @NotNull(message = "Indica el avance.") @Min(value = 0, message = "El avance mínimo es 0 %.") @Max(value = 100, message = "El avance máximo es 100 %.") Integer avance) {}

    public record FechaEntrega(
            @NotNull(message = "Indica la fecha de entrega.") @FutureOrPresent(message = "La fecha de entrega no puede estar en el pasado.") LocalDate fechaEntrega) {}

    public record Estado(boolean activo, String aviso) {}
}

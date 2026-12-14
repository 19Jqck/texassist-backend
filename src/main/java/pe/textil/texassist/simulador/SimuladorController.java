package pe.textil.texassist.simulador;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Simulador del sistema de piso (solo demostracion). Solo Planeamiento y solo si app.demo.simulador=true;
 * con el flag en false este controlador no se registra y sus rutas responden 404.
 */
@RestController
@RequestMapping("/api/simulador")
@Validated
@PreAuthorize("hasRole('PLANEAMIENTO')")
@ConditionalOnProperty(prefix = "app.demo", name = "simulador", havingValue = "true")
public class SimuladorController {

    private final SimuladorService simulador;

    public SimuladorController(SimuladorService simulador) {
        this.simulador = simulador;
    }

    @GetMapping("/estado")
    public SimuladorDtos.Estado estado() {
        return new SimuladorDtos.Estado(true, "Simulador del sistema de piso: solo para demostración. "
                + "En producción estos datos vienen del MES de TDV y TexAssist solo los consulta.");
    }

    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> registrar(@Valid @RequestBody SimuladorDtos.NuevoPedido req) {
        return Map.of("codigo", simulador.registrar(req));
    }

    @PatchMapping("/pedidos/{codigo}/etapas/{area}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void avance(@PathVariable @Pattern(regexp = "\\d{4,6}") String codigo,
                       @PathVariable @Pattern(regexp = "[A-Z]{3}") String area,
                       @Valid @RequestBody SimuladorDtos.Avance req) {
        simulador.actualizarAvance(codigo, area, req.avance());
    }

    @PatchMapping("/pedidos/{codigo}/fecha-entrega")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void fecha(@PathVariable @Pattern(regexp = "\\d{4,6}") String codigo,
                      @Valid @RequestBody SimuladorDtos.FechaEntrega req) {
        simulador.cambiarFecha(codigo, req);
    }
}

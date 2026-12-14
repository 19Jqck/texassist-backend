package pe.textil.texassist.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.textil.texassist.dto.IncidenciaDtos;
import pe.textil.texassist.security.SecurityUtils;
import pe.textil.texassist.service.IncidenciaService;

import java.util.List;

@RestController
@RequestMapping("/api/incidencias")
public class IncidenciaController {

    private final IncidenciaService incidencias;

    public IncidenciaController(IncidenciaService incidencias) {
        this.incidencias = incidencias;
    }

    @GetMapping
    public List<IncidenciaDtos.IncidenciaDto> listar() {
        return incidencias.listar(SecurityUtils.usuarioActual());
    }

    /** Quien esta en la maquina comunica la incidencia; el supervisor la atiende (RN03). */
    @PostMapping
    @PreAuthorize("hasRole('OPERARIO')")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenciaDtos.IncidenciaDto reportar(@Valid @RequestBody IncidenciaDtos.CrearRequest req) {
        return incidencias.reportar(req, SecurityUtils.usuarioActual());
    }

    /** RN03: solo el supervisor decide sobre la incidencia. */
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public IncidenciaDtos.IncidenciaDto cambiarEstado(@PathVariable Long id,
                                                      @Valid @RequestBody IncidenciaDtos.CambiarEstadoRequest req) {
        return incidencias.cambiarEstado(id, req, SecurityUtils.usuarioActual());
    }
}

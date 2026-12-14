package pe.textil.texassist.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.textil.texassist.dto.AsistenteDtos;
import pe.textil.texassist.dto.PanelDtos;
import pe.textil.texassist.security.SecurityUtils;
import pe.textil.texassist.service.ConocimientoService;
import pe.textil.texassist.service.PanelService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ConocimientoController {

    private final ConocimientoService conocimiento;
    private final PanelService panel;

    public ConocimientoController(ConocimientoService conocimiento, PanelService panel) {
        this.conocimiento = conocimiento;
        this.panel = panel;
    }

    @GetMapping("/procedimientos")
    public List<AsistenteDtos.ProcedimientoDto> procedimientos() {
        return conocimiento.procedimientosVisibles(SecurityUtils.usuarioActual());
    }

    @PostMapping("/procedimientos")
    @PreAuthorize("hasRole('PLANEAMIENTO')")
    @ResponseStatus(HttpStatus.CREATED)
    public AsistenteDtos.ProcedimientoDto crearProcedimiento(@Valid @RequestBody AsistenteDtos.CrearProcedimientoRequest req) {
        return conocimiento.crear(req, SecurityUtils.usuarioActual());
    }

    @PatchMapping("/procedimientos/{id}")
    @PreAuthorize("hasRole('PLANEAMIENTO')")
    public AsistenteDtos.ProcedimientoDto editarProcedimiento(@PathVariable Long id,
                                                              @Valid @RequestBody AsistenteDtos.EditarProcedimientoRequest req) {
        return conocimiento.editar(id, req, SecurityUtils.usuarioActual());
    }

    @GetMapping("/procedimientos/{id}/versiones")
    public List<AsistenteDtos.VersionDto> versiones(@PathVariable Long id) {
        return conocimiento.historial(id, SecurityUtils.usuarioActual());
    }

    @GetMapping("/procedimientos/{id}")
    public AsistenteDtos.ProcedimientoDto procedimiento(@PathVariable Long id) {
        return conocimiento.procedimiento(id, SecurityUtils.usuarioActual());
    }

    @GetMapping("/responsables")
    public List<AsistenteDtos.ResponsableDto> matriz() {
        return conocimiento.matriz(SecurityUtils.usuarioActual());
    }

    @GetMapping("/catalogos")
    public PanelDtos.Catalogo catalogos() {
        return conocimiento.catalogo();
    }

    @GetMapping("/consultas/sin-respuesta")
    @PreAuthorize("hasRole('PLANEAMIENTO')")
    public List<PanelDtos.ConsultaSinRespuesta> sinRespuesta() {
        return conocimiento.sinRespuesta(SecurityUtils.usuarioActual());
    }

    @PostMapping("/consultas/{id}/descartar")
    @PreAuthorize("hasRole('PLANEAMIENTO')")
    public org.springframework.http.ResponseEntity<Void> descartar(@PathVariable Long id,
                                                                    @Valid @RequestBody PanelDtos.DescartarRequest req) {
        conocimiento.descartar(id, req.motivo(), SecurityUtils.usuarioActual());
        return org.springframework.http.ResponseEntity.noContent().build();
    }

    @GetMapping("/panel/resumen")
    @PreAuthorize("hasRole('PLANEAMIENTO')")
    public PanelDtos.Resumen resumen() {
        return panel.resumen(SecurityUtils.usuarioActual());
    }
}

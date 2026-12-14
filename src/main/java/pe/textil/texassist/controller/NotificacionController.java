package pe.textil.texassist.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.textil.texassist.dto.PanelDtos;
import pe.textil.texassist.security.SecurityUtils;
import pe.textil.texassist.service.NotificacionService;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService service;

    public NotificacionController(NotificacionService service) {
        this.service = service;
    }

    @GetMapping
    public PanelDtos.Bandeja bandeja() {
        return service.bandeja(SecurityUtils.usuarioActual());
    }

    @PatchMapping("/{id}/leida")
    public ResponseEntity<Void> leida(@PathVariable Long id) {
        service.marcarLeida(id, SecurityUtils.usuarioActual());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/leer-todas")
    public ResponseEntity<Void> leerTodas() {
        service.marcarTodas(SecurityUtils.usuarioActual());
        return ResponseEntity.noContent().build();
    }
}

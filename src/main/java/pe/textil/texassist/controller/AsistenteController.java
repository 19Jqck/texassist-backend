package pe.textil.texassist.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import pe.textil.texassist.dto.AsistenteDtos;
import pe.textil.texassist.security.SecurityUtils;
import pe.textil.texassist.service.AsistenteService;

import java.util.List;

@RestController
@RequestMapping("/api/asistente")
public class AsistenteController {

    private final AsistenteService asistente;

    public AsistenteController(AsistenteService asistente) {
        this.asistente = asistente;
    }

    @PostMapping("/consultar")
    public AsistenteDtos.Respuesta consultar(@Valid @RequestBody AsistenteDtos.ConsultaRequest req) {
        return asistente.consultar(req.pregunta(), SecurityUtils.usuarioActual());
    }

    @GetMapping("/sugerencias")
    public List<String> sugerencias() {
        return asistente.sugerenciasPorRol(SecurityUtils.usuarioActual());
    }
}

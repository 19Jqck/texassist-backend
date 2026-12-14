package pe.textil.texassist.controller;

import jakarta.validation.constraints.Pattern;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import pe.textil.texassist.dto.PedidoDtos;
import pe.textil.texassist.exception.ApiException;
import pe.textil.texassist.security.SecurityUtils;
import pe.textil.texassist.service.PedidoService;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Validated
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPERVISOR','PLANEAMIENTO')")
    public List<PedidoDtos.PedidoVista> listar() {
        return pedidoService.listar(SecurityUtils.usuarioActual());
    }

    @GetMapping("/{codigo}")
    public PedidoDtos.PedidoVista detalle(@PathVariable @Pattern(regexp = "[A-Za-z0-9-]{1,10}") String codigo) {
        return pedidoService.buscarVista(codigo, SecurityUtils.usuarioActual())
                .orElseThrow(() -> ApiException.noEncontrado("No existe el pedido " + codigo + "."));
    }

}

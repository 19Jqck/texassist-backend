package pe.textil.texassist.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.textil.texassist.dto.PedidoDtos;
import pe.textil.texassist.model.*;
import pe.textil.texassist.repository.PedidoRepository;
import pe.textil.texassist.security.UsuarioAutenticado;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PedidoService {

    private final PedidoRepository pedidos;
    private final RiesgoService riesgoService;

    public PedidoService(PedidoRepository pedidos, RiesgoService riesgoService) {
        this.pedidos = pedidos;
        this.riesgoService = riesgoService;
    }

    @Transactional(readOnly = true)
    public Optional<PedidoDtos.PedidoVista> buscarVista(String codigo, UsuarioAutenticado u) {
        return pedidos.findByCodigo(codigo.trim()).map(p -> {
            PedidoDtos.Riesgo riesgo = u.esOperario() ? null
                    : riesgoService.evaluar(List.of(p), LocalDate.now()).get(p.getCodigo());
            return vista(p, u, riesgo);
        });
    }

    @Transactional(readOnly = true)
    public List<PedidoDtos.PedidoVista> listar(UsuarioAutenticado u) {
        List<Pedido> lista = pedidos.findAllByOrderByFechaEntregaAsc();
        if (u.esSupervisor()) {
            // El supervisor trabaja su cola: pedidos que aun deben pasar (o estan pasando) por su area
            lista = lista.stream().filter(p -> p.getEtapas().stream().anyMatch(e ->
                    e.getArea().getCodigo().equals(u.areaCodigo()) && e.getEstado() != EstadoEtapa.COMPLETADO)).toList();
        }
        Map<String, PedidoDtos.Riesgo> riesgos = riesgoService.evaluar(lista, LocalDate.now());
        return lista.stream().map(p -> vista(p, u, riesgos.get(p.getCodigo()))).toList();
    }

    /** Arma la vista segun el perfil (RNF02). */
    PedidoDtos.PedidoVista vista(Pedido p, UsuarioAutenticado u, PedidoDtos.Riesgo riesgo) {
        Optional<PedidoEtapa> actual = p.etapaActual();
        // Todos ven la barra completa del proceso; al operario se le ocultan cliente, cantidad, fecha y riesgo (RNF02).
        List<PedidoDtos.Etapa> etapas = p.etapasOrdenadas().stream()
                .map(e -> new PedidoDtos.Etapa(e.getArea().getCodigo(), e.getArea().getNombre(),
                        e.getArea().getOrden(), e.getAvance(), e.getEstado().name()))
                .toList();
        boolean completo = actual.isEmpty();
        return new PedidoDtos.PedidoVista(
                p.getCodigo(),
                p.getProducto(),
                u.esOperario() ? null : p.getCantidad(),
                u.esPlaneamiento() ? p.getCliente() : null,
                u.esOperario() ? null : Mapper.fecha(p.getFechaEntrega()),
                u.esOperario() ? null : p.getPrioridad(),
                completo ? "Terminado" : actual.get().getArea().getNombre(),
                completo ? Integer.valueOf(100) : actual.get().getAvance(),
                p.avanceGlobal(),
                etapas,
                u.esOperario() ? null : riesgo,
                p.getFuente(),
                Mapper.fechaHora(p.getActualizadoEn()),
                u.esOperario());
    }
}

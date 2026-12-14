package pe.textil.texassist.simulador;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.textil.texassist.exception.ApiException;
import pe.textil.texassist.model.EstadoEtapa;
import pe.textil.texassist.model.Pedido;
import pe.textil.texassist.model.PedidoEtapa;
import pe.textil.texassist.repository.AreaRepository;
import pe.textil.texassist.repository.PedidoRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Hace de sistema de piso (MES) para la demo. No forma parte del asistente: TexAssist solo CONSULTA
 * estos datos. Se apaga con app.demo.simulador=false y entonces este bean y su API no existen.
 */
@Service
@ConditionalOnProperty(prefix = "app.demo", name = "simulador", havingValue = "true")
public class SimuladorService {

    private final PedidoRepository pedidos;
    private final AreaRepository areas;

    public SimuladorService(PedidoRepository pedidos, AreaRepository areas) {
        this.pedidos = pedidos;
        this.areas = areas;
    }

    @Transactional
    public String registrar(SimuladorDtos.NuevoPedido req) {
        if (pedidos.findByCodigo(req.codigo()).isPresent()) {
            throw ApiException.reglaNegocio("Ya existe el pedido " + req.codigo() + ".");
        }
        Pedido p = Pedido.simulado(req.codigo(), req.cliente().trim(), req.producto().trim(), req.cantidad(),
                req.fechaEntrega(), req.prioridad(), areas.findAllByOrderByOrdenAsc(), LocalDateTime.now());
        pedidos.save(p);
        return p.getCodigo();
    }

    /** Respeta la secuencia productiva: una etapa no avanza si la anterior no termino. */
    @Transactional
    public void actualizarAvance(String codigo, String areaCodigo, int avance) {
        Pedido p = buscar(codigo);
        List<PedidoEtapa> etapas = p.etapasOrdenadas();
        int i = -1;
        for (int k = 0; k < etapas.size(); k++) {
            if (etapas.get(k).getArea().getCodigo().equals(areaCodigo)) i = k;
        }
        if (i < 0) throw ApiException.noEncontrado("El pedido no tiene la etapa " + areaCodigo + ".");
        validarSecuencia(etapas, i, avance);
        PedidoEtapa e = etapas.get(i);
        e.setAvance(avance);
        e.setEstado(avance == 0 ? EstadoEtapa.PENDIENTE : avance == 100 ? EstadoEtapa.COMPLETADO : EstadoEtapa.EN_PROCESO);
        p.setActualizadoEn(LocalDateTime.now());
    }

    public static void validarSecuencia(List<PedidoEtapa> etapas, int i, int avance) {
        if (avance > 0 && i > 0 && etapas.get(i - 1).getEstado() != EstadoEtapa.COMPLETADO) {
            throw ApiException.reglaNegocio(etapas.get(i).getArea().getNombre() + " no puede avanzar: "
                    + etapas.get(i - 1).getArea().getNombre() + " aún no termina.");
        }
        if (avance < 100 && i + 1 < etapas.size() && etapas.get(i + 1).getAvance() > 0) {
            throw ApiException.reglaNegocio(etapas.get(i).getArea().getNombre() + " debe quedar en 100 %: "
                    + etapas.get(i + 1).getArea().getNombre() + " ya empezó.");
        }
    }

    @Transactional
    public void cambiarFecha(String codigo, SimuladorDtos.FechaEntrega req) {
        Pedido p = buscar(codigo);
        p.setFechaEntrega(req.fechaEntrega());
        p.setActualizadoEn(LocalDateTime.now());
    }

    private Pedido buscar(String codigo) {
        return pedidos.findByCodigo(codigo).orElseThrow(() -> ApiException.noEncontrado("No existe el pedido " + codigo + "."));
    }
}

package pe.textil.texassist.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.textil.texassist.dto.PanelDtos;
import pe.textil.texassist.dto.PedidoDtos;
import pe.textil.texassist.model.EstadoIncidencia;
import pe.textil.texassist.nlp.NlpClient;
import pe.textil.texassist.repository.AreaRepository;
import pe.textil.texassist.repository.ConsultaRepository;
import pe.textil.texassist.repository.IncidenciaRepository;
import pe.textil.texassist.security.UsuarioAutenticado;

import java.time.LocalDate;
import java.util.List;

@Service
public class PanelService {

    private final ConsultaRepository consultas;
    private final IncidenciaRepository incidencias;
    private final AreaRepository areas;
    private final PedidoService pedidoService;
    private final ConocimientoService conocimiento;
    private final NlpClient nlp;

    public PanelService(ConsultaRepository consultas, IncidenciaRepository incidencias, AreaRepository areas,
                        PedidoService pedidoService, ConocimientoService conocimiento, NlpClient nlp) {
        this.consultas = consultas;
        this.incidencias = incidencias;
        this.areas = areas;
        this.pedidoService = pedidoService;
        this.conocimiento = conocimiento;
        this.nlp = nlp;
    }

    @Transactional(readOnly = true)
    public PanelDtos.Resumen resumen(UsuarioAutenticado u) {
        var inicioDia = LocalDate.now().atStartOfDay();
        long total = consultas.countByCreadaEnAfter(inicioDia);
        long respondidas = consultas.countByCreadaEnAfterAndRespondidaTrue(inicioDia);
        long abiertas = u.esSupervisor()
                ? areas.findByCodigo(u.areaCodigo())
                    .map(a -> incidencias.countByAreaIdAndEstadoNot(a.getId(), EstadoIncidencia.CERRADA)).orElse(0L)
                : incidencias.countByEstadoNot(EstadoIncidencia.CERRADA);
        List<PedidoDtos.PedidoVista> pedidos = pedidoService.listar(u);
        long activos = pedidos.stream().filter(p -> !"Terminado".equals(p.etapaActual())).count();
        long enRiesgo = pedidos.stream().filter(p -> p.riesgo() != null && "ALTO".equals(p.riesgo().nivel())).count();
        var vacios = conocimiento.sinRespuesta(u).stream().limit(5).toList();
        int tasa = total == 0 ? 100 : (int) Math.round(respondidas * 100.0 / total);
        return new PanelDtos.Resumen(total, respondidas, tasa, abiertas, activos, enRiesgo, nlp.disponible(), vacios);
    }
}

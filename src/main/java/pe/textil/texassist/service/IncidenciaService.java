package pe.textil.texassist.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.textil.texassist.dto.IncidenciaDtos;
import pe.textil.texassist.exception.ApiException;
import pe.textil.texassist.model.Area;
import pe.textil.texassist.model.EstadoIncidencia;
import pe.textil.texassist.model.Incidencia;
import pe.textil.texassist.repository.AreaRepository;
import pe.textil.texassist.repository.IncidenciaRepository;
import pe.textil.texassist.repository.PedidoRepository;
import pe.textil.texassist.repository.UsuarioRepository;
import pe.textil.texassist.security.UsuarioAutenticado;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * RN03 - Control humano: el asistente solo SUGIERE reportar. La incidencia queda REPORTADA
 * y es el supervisor del area quien decide atenderla o cerrarla.
 */
@Service
public class IncidenciaService {

    private final IncidenciaRepository incidencias;
    private final AreaRepository areas;
    private final UsuarioRepository usuarios;
    private final PedidoRepository pedidos;
    private final ConocimientoService conocimiento;
    private final NotificacionService notificaciones;

    public IncidenciaService(IncidenciaRepository incidencias, AreaRepository areas, UsuarioRepository usuarios,
                             PedidoRepository pedidos, ConocimientoService conocimiento,
                             NotificacionService notificaciones) {
        this.notificaciones = notificaciones;
        this.incidencias = incidencias;
        this.areas = areas;
        this.usuarios = usuarios;
        this.pedidos = pedidos;
        this.conocimiento = conocimiento;
    }

    @Transactional
    public IncidenciaDtos.IncidenciaDto reportar(IncidenciaDtos.CrearRequest req, UsuarioAutenticado u) {
        // Solo el operario reporta, y solo en su area.
        if (!u.esOperario() || !req.areaCodigo().equals(u.areaCodigo())) {
            throw ApiException.prohibido("Solo puedes reportar incidencias de tu área.");
        }
        Area area = areas.findByCodigo(req.areaCodigo())
                .orElseThrow(() -> ApiException.reglaNegocio("El área seleccionada no existe."));
        String pedido = req.pedidoCodigo() == null || req.pedidoCodigo().isBlank() ? null : req.pedidoCodigo().trim();
        if (pedido != null && pedidos.findByCodigo(pedido).isEmpty()) {
            throw ApiException.reglaNegocio("El pedido " + pedido + " no existe. Verifica el código o déjalo vacío.");
        }
        Incidencia i = new Incidencia();
        i.setCodigo("TMP-" + UUID.randomUUID().toString().substring(0, 16));
        i.setArea(area);
        i.setTipo(req.tipo());
        i.setDescripcion(req.descripcion().trim());
        i.setPedidoCodigo(pedido);
        i.setReportadoPor(usuarios.getReferenceById(u.id()));
        i.setResponsable(conocimiento.responsable(area.getCodigo(), req.tipo()).orElse(null));
        i.setEstado(EstadoIncidencia.REPORTADA);
        i.setCreadaEn(LocalDateTime.now());
        incidencias.save(i);
        i.setCodigo("INC-" + i.getCreadaEn().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + String.format("%03d", i.getId()));
        incidencias.save(i);
        notificaciones.notificarSupervisores(area.getCodigo(), u.id(), "INCIDENCIA_NUEVA",
                u.nombre() + " reportó " + i.getCodigo(),
                i.getTipo().getEtiqueta() + " en " + area.getNombre() + ": " + i.getDescripcion()
                        + (pedido != null ? " (pedido " + pedido + ")" : "")
                        + (i.getResponsable() != null ? ". Responsable según matriz: " + i.getResponsable().getCargo() + "." : ""),
                "/incidencias");
        return Mapper.incidencia(i);
    }

    @Transactional(readOnly = true)
    public List<IncidenciaDtos.IncidenciaDto> listar(UsuarioAutenticado u) {
        List<Incidencia> lista = switch (u.rol()) {
            case OPERARIO -> incidencias.findByReportadoPorIdOrderByCreadaEnDesc(u.id());
            case SUPERVISOR -> areas.findByCodigo(u.areaCodigo())
                    .map(a -> incidencias.findByAreaIdOrderByCreadaEnDesc(a.getId())).orElse(List.of());
            case PLANEAMIENTO -> incidencias.findAllByOrderByCreadaEnDesc();
        };
        return lista.stream().map(Mapper::incidencia).toList();
    }

    @Transactional
    public IncidenciaDtos.IncidenciaDto cambiarEstado(Long id, IncidenciaDtos.CambiarEstadoRequest req, UsuarioAutenticado u) {
        Incidencia i = incidencias.findById(id).orElseThrow(() -> ApiException.noEncontrado("Incidencia no encontrada."));
        if (!u.esSupervisor() || !i.getArea().getCodigo().equals(u.areaCodigo())) {
            throw ApiException.prohibido("Solo el supervisor del área puede gestionar esta incidencia.");
        }
        EstadoIncidencia actual = i.getEstado();
        EstadoIncidencia nuevo = req.estado();
        boolean valida = (actual == EstadoIncidencia.REPORTADA && nuevo != EstadoIncidencia.REPORTADA)
                || (actual == EstadoIncidencia.EN_ATENCION && nuevo == EstadoIncidencia.CERRADA);
        if (!valida) {
            throw ApiException.reglaNegocio("No se puede pasar de " + actual + " a " + nuevo + ".");
        }
        if (nuevo == EstadoIncidencia.CERRADA && (req.observacion() == null || req.observacion().isBlank())) {
            throw ApiException.reglaNegocio("Para cerrar la incidencia registra qué acción se tomó.");
        }
        i.setEstado(nuevo);
        i.setAtendidaPor(usuarios.getReferenceById(u.id()));
        i.setAtendidaEn(LocalDateTime.now());
        if (req.observacion() != null && !req.observacion().isBlank()) i.setObservacion(req.observacion().trim());
        incidencias.save(i);
        Long reportante = i.getReportadoPor().getId();
        if (!reportante.equals(u.id())) {
            if (nuevo == EstadoIncidencia.EN_ATENCION) {
                notificaciones.notificar(reportante, "INCIDENCIA_ATENCION", "Tu incidencia " + i.getCodigo() + " está en atención",
                        u.nombre() + " (Supervisor de " + i.getArea().getNombre() + ") ya la está atendiendo.", "/incidencias");
            } else {
                notificaciones.notificar(reportante, "INCIDENCIA_CERRADA", "Tu incidencia " + i.getCodigo() + " fue cerrada",
                        "Cerrada por " + u.nombre() + ". Acción tomada: " + i.getObservacion(), "/incidencias");
            }
        }
        return Mapper.incidencia(i);
    }
}

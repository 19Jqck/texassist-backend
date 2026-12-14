package pe.textil.texassist.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.textil.texassist.dto.AsistenteDtos;
import pe.textil.texassist.dto.PanelDtos;
import pe.textil.texassist.exception.ApiException;
import pe.textil.texassist.model.Area;
import pe.textil.texassist.model.Procedimiento;
import pe.textil.texassist.model.Rol;
import pe.textil.texassist.model.VacioDescartado;
import pe.textil.texassist.model.VacioResuelto;
import pe.textil.texassist.repository.VacioDescartadoRepository;
import pe.textil.texassist.repository.ProcedimientoVersionRepository;
import pe.textil.texassist.repository.UsuarioRepository;
import pe.textil.texassist.model.ProcedimientoVersion;
import pe.textil.texassist.repository.VacioResueltoRepository;
import pe.textil.texassist.model.Responsable;
import pe.textil.texassist.model.TipoIncidencia;
import pe.textil.texassist.repository.AreaRepository;
import pe.textil.texassist.repository.ConsultaRepository;
import pe.textil.texassist.repository.ProcedimientoRepository;
import pe.textil.texassist.repository.ResponsableRepository;
import pe.textil.texassist.security.UsuarioAutenticado;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Procedimientos, matriz de responsables, catalogos y vacios de conocimiento. */
@Service
@Transactional(readOnly = true)
public class ConocimientoService {

    private final ProcedimientoRepository procedimientos;
    private final ResponsableRepository responsables;
    private final AreaRepository areas;
    private final ConsultaRepository consultas;
    private final AccesoService acceso;
    private final VacioResueltoRepository vaciosResueltos;
    private final VacioDescartadoRepository vaciosDescartados;
    private final NotificacionService notificaciones;
    private final ProcedimientoVersionRepository versiones;
    private final UsuarioRepository usuarios;

    public ConocimientoService(ProcedimientoRepository procedimientos, ResponsableRepository responsables,
                               AreaRepository areas, ConsultaRepository consultas, AccesoService acceso,
                               VacioResueltoRepository vaciosResueltos, VacioDescartadoRepository vaciosDescartados,
                               NotificacionService notificaciones, ProcedimientoVersionRepository versiones,
                               UsuarioRepository usuarios) {
        this.versiones = versiones;
        this.usuarios = usuarios;
        this.vaciosResueltos = vaciosResueltos;
        this.vaciosDescartados = vaciosDescartados;
        this.notificaciones = notificaciones;
        this.procedimientos = procedimientos;
        this.responsables = responsables;
        this.areas = areas;
        this.consultas = consultas;
        this.acceso = acceso;
    }

    public List<Procedimiento> todosLosProcedimientos() {
        return procedimientos.findAll();
    }

    public List<AsistenteDtos.ProcedimientoDto> procedimientosVisibles(UsuarioAutenticado u) {
        return procedimientos.findAll().stream()
                .filter(p -> acceso.puedeVer(u, p))
                .sorted(Comparator.comparing(Procedimiento::getCodigo))
                .map(Mapper::procedimiento)
                .toList();
    }

    public AsistenteDtos.ProcedimientoDto procedimiento(Long id, UsuarioAutenticado u) {
        Procedimiento p = procedimientos.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("Procedimiento no encontrado."));
        if (!acceso.puedeVer(u, p)) throw ApiException.prohibido("Este procedimiento no corresponde a tu perfil.");
        return Mapper.procedimiento(p);
    }

    public Optional<Responsable> responsable(String areaCodigo, TipoIncidencia tipo) {
        if (areaCodigo == null) return Optional.empty();
        return responsables.findByAreaCodigoAndTipoIncidencia(areaCodigo, tipo == null ? TipoIncidencia.CONSULTA_GENERAL : tipo);
    }

    /** Operario y Supervisor: matriz de su area. Planeamiento: matriz de toda la planta. */
    public List<AsistenteDtos.ResponsableDto> matriz(UsuarioAutenticado u) {
        return responsables.findAllByOrderByAreaOrdenAscTipoIncidenciaAsc().stream()
                .filter(r -> u.esPlaneamiento() || r.getArea().getCodigo().equals(u.areaCodigo()))
                .map(Mapper::responsable)
                .toList();
    }

    public PanelDtos.Catalogo catalogo() {
        return new PanelDtos.Catalogo(
                areas.findAllByOrderByOrdenAsc().stream().map(a -> new PanelDtos.Item(a.getCodigo(), a.getNombre())).toList(),
                Arrays.stream(TipoIncidencia.values()).map(t -> new PanelDtos.Item(t.name(), t.getEtiqueta())).toList());
    }

    /** RF05: consultas que el asistente no pudo responder (vacios de conocimiento a documentar). */
    public List<PanelDtos.ConsultaSinRespuesta> sinRespuesta(UsuarioAutenticado u) {
        var lista = u.esSupervisor()
                ? consultas.findTop50ByRespondidaFalseAndUsuarioAreaIdOrderByCreadaEnDesc(
                        areas.findByCodigo(u.areaCodigo()).map(a -> a.getId()).orElse(-1L))
                : consultas.findTop50ByRespondidaFalseOrderByCreadaEnDesc();
        Set<Long> resueltos = vaciosResueltos.findAll().stream().map(VacioResuelto::getConsultaId)
                .collect(Collectors.toCollection(HashSet::new));
        vaciosDescartados.findAll().forEach(d -> resueltos.add(d.getConsultaId()));
        return lista.stream().filter(c -> !resueltos.contains(c.getId())).map(c -> new PanelDtos.ConsultaSinRespuesta(c.getId(), c.getPregunta(),
                c.getUsuario().getNombreCompleto(),
                c.getUsuario().getArea() != null ? c.getUsuario().getArea().getNombre() : "Planeamiento",
                c.getConfianza(), c.getDerivadaA(), Mapper.fechaHora(c.getCreadaEn()))).toList();
    }

    /**
     * Documenta un procedimiento nuevo (v1.0, vigente hoy). Si viene de un vacio de conocimiento,
     * lo marca como resuelto. El asistente lo usa de inmediato porque lee los procedimientos en cada consulta.
     * Solo Planeamiento (defensa en profundidad ademas de @PreAuthorize).
     */
    @Transactional
    public AsistenteDtos.ProcedimientoDto crear(AsistenteDtos.CrearProcedimientoRequest req, UsuarioAutenticado u) {
        String areaCodigo = req.areaCodigo() == null || req.areaCodigo().isBlank() ? null : req.areaCodigo();
        if (!u.esPlaneamiento()) {
            throw ApiException.prohibido("Solo Planeamiento administra los procedimientos.");
        }
        Area area = areaCodigo == null ? null : areas.findByCodigo(areaCodigo)
                .orElseThrow(() -> ApiException.reglaNegocio("El área seleccionada no existe."));
        String prefijo = "POE-" + (area != null ? area.getCodigo() : "GEN") + "-";
        int siguiente = procedimientos.findAll().stream()
                .map(Procedimiento::getCodigo).filter(c -> c.startsWith(prefijo))
                .mapToInt(c -> { try { return Integer.parseInt(c.substring(prefijo.length())); } catch (NumberFormatException e) { return 0; } })
                .max().orElse(0) + 1;
        List<String> pasos = req.pasos().stream().map(String::trim).filter(x -> !x.isEmpty()).toList();
        String palabras = req.palabrasClave() == null ? "" : req.palabrasClave().trim();
        Procedimiento p = procedimientos.save(new Procedimiento(
                prefijo + String.format("%03d", siguiente), req.titulo().trim(), area, req.categoria(),
                String.join("\n", pasos), palabras.isEmpty() ? req.titulo().trim() : palabras,
                "1.0", LocalDate.now(), "Documentado en TexAssist por " + u.nombre(), req.rolMinimo()));
        if (req.consultaId() != null && consultas.existsById(req.consultaId())
                && !vaciosResueltos.existsById(req.consultaId())) {
            vaciosResueltos.save(new VacioResuelto(req.consultaId(), p.getId(), u.id(), LocalDateTime.now()));
            consultas.findById(req.consultaId()).ifPresent(c -> {
                if (!c.getUsuario().getId().equals(u.id())) {
                    notificaciones.notificar(c.getUsuario().getId(), "VACIO_DOCUMENTADO",
                            "Ya hay respuesta a tu pregunta",
                            "\"" + c.getPregunta() + "\" ahora está documentada en " + p.getCodigo() + " v1.0 por "
                                    + u.nombre() + ". Pregúntale de nuevo al asistente.", "/asistente");
                }
            });
        }
        return Mapper.procedimiento(p);
    }

    /**
     * Descarta un vacio que no es una consulta real (saludo, prueba, fuera del alcance de la planta).
     * Queda registrado quien lo descarto y por que.
     */
    @Transactional
    public void descartar(Long consultaId, String motivo, UsuarioAutenticado u) {
        var c = consultas.findById(consultaId).orElseThrow(() -> ApiException.noEncontrado("Consulta no encontrada."));
        if (c.isRespondida()) throw ApiException.reglaNegocio("Esa consulta sí fue respondida.");
        if (u.esSupervisor() && (c.getUsuario().getArea() == null
                || !c.getUsuario().getArea().getCodigo().equals(u.areaCodigo()))) {
            throw ApiException.prohibido("Solo puedes gestionar los vacíos de tu área.");
        }
        if (vaciosDescartados.existsById(consultaId) || vaciosResueltos.existsById(consultaId)) {
            throw ApiException.reglaNegocio("Ese vacío ya fue gestionado.");
        }
        vaciosDescartados.save(new VacioDescartado(consultaId, motivo.trim(), u.id(), LocalDateTime.now()));
    }

    /**
     * Edita un procedimiento creando una NUEVA version vigente desde hoy (2.1 -> 2.2).
     * La version anterior se guarda completa en el historial con quien la cambio y por que.
     * Supervisor: solo procedimientos de su area (no generales ni de Planeamiento). Planeamiento: cualquiera.
     */
    @Transactional
    public AsistenteDtos.ProcedimientoDto editar(Long id, AsistenteDtos.EditarProcedimientoRequest req, UsuarioAutenticado u) {
        Procedimiento p = procedimientos.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("Procedimiento no encontrado."));
        if (!puedeEditar(u, p)) {
            throw ApiException.prohibido("Solo Planeamiento administra los procedimientos.");
        }
        List<String> pasos = req.pasos().stream().map(String::trim).filter(x -> !x.isEmpty()).toList();
        String pasosTexto = String.join("\n", pasos);
        String palabras = req.palabrasClave() == null || req.palabrasClave().isBlank() ? p.getPalabrasClave() : req.palabrasClave().trim();
        if (pasosTexto.equals(p.getPasos()) && req.titulo().trim().equals(p.getTitulo()) && palabras.equals(p.getPalabrasClave())) {
            throw ApiException.reglaNegocio("No hay cambios respecto a la versión vigente.");
        }
        String nueva = siguienteVersion(p.getVersion());
        versiones.save(new ProcedimientoVersion(p, nueva, req.motivoCambio().trim(), usuarios.getReferenceById(u.id())));
        p.actualizar(req.titulo().trim(), pasosTexto, palabras, nueva, LocalDate.now());
        return Mapper.procedimiento(procedimientos.save(p));
    }

    public List<AsistenteDtos.VersionDto> historial(Long id, UsuarioAutenticado u) {
        Procedimiento p = procedimientos.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("Procedimiento no encontrado."));
        if (!acceso.puedeVer(u, p)) throw ApiException.prohibido("Este procedimiento no corresponde a tu perfil.");
        return versiones.findByProcedimientoIdOrderByEditadoEnDesc(id).stream()
                .map(v -> new AsistenteDtos.VersionDto(v.getVersion(), v.getTitulo(),
                        Arrays.stream(v.getPasos().split("\n")).map(String::trim).filter(x -> !x.isEmpty()).toList(),
                        Mapper.fecha(v.getFechaVigencia()), v.getReemplazadaPor(), v.getMotivoCambio(),
                        v.getEditadoPor().getNombreCompleto(), Mapper.fechaHora(v.getEditadoEn())))
                .toList();
    }

    public boolean puedeEditar(UsuarioAutenticado u, Procedimiento p) {
        // Planeamiento es el unico rol que administra la base de conocimiento.
        return u.esPlaneamiento();
    }

    /** "2.1" -> "2.2"; "1.9" -> "1.10"; valores raros -> "1.1". */
    static String siguienteVersion(String actual) {
        try {
            String[] partes = actual.split("\\.");
            int mayor = Integer.parseInt(partes[0]);
            int menor = partes.length > 1 ? Integer.parseInt(partes[1]) : 0;
            return mayor + "." + (menor + 1);
        } catch (RuntimeException e) {
            return "1.1";
        }
    }
}

package pe.textil.texassist.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.textil.texassist.config.AppProperties;
import pe.textil.texassist.dto.AsistenteDtos.Fuente;
import pe.textil.texassist.dto.AsistenteDtos.Respuesta;
import pe.textil.texassist.dto.PedidoDtos;
import pe.textil.texassist.exception.ApiException;
import pe.textil.texassist.model.*;
import pe.textil.texassist.nlp.MotorBasico;
import pe.textil.texassist.nlp.NlpClient;
import pe.textil.texassist.nlp.NlpModels;
import pe.textil.texassist.repository.AreaRepository;
import pe.textil.texassist.repository.ConsultaRepository;
import pe.textil.texassist.repository.UsuarioRepository;
import pe.textil.texassist.security.UsuarioAutenticado;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Nucleo del asistente. Reglas clave:
 *  - RN01/RF04: toda respuesta lleva fuente y version/fecha.
 *  - RN02/RF05: si la confianza es baja NO se inventa: se reconoce y se deriva al responsable.
 *  - RN03: el asistente nunca ejecuta acciones criticas; solo orienta y sugiere reportar.
 *  - RNF02: solo se usa informacion visible para el perfil del usuario.
 */
@Service
public class AsistenteService {

    private static final Logger log = LoggerFactory.getLogger(AsistenteService.class);

    private final ConocimientoService conocimiento;
    private final AccesoService acceso;
    private final PedidoService pedidoService;
    private final NlpClient nlp;
    private final ConsultaRepository consultas;
    private final UsuarioRepository usuarios;
    private final AreaRepository areas;
    private final AppProperties props;

    public AsistenteService(ConocimientoService conocimiento, AccesoService acceso, PedidoService pedidoService,
                            NlpClient nlp, ConsultaRepository consultas, UsuarioRepository usuarios,
                            AreaRepository areas, AppProperties props) {
        this.conocimiento = conocimiento;
        this.acceso = acceso;
        this.pedidoService = pedidoService;
        this.nlp = nlp;
        this.consultas = consultas;
        this.usuarios = usuarios;
        this.areas = areas;
        this.props = props;
    }

    /** Resultado interno: la respuesta + lo que se registra en la bitacora. */
    private record Resultado(Respuesta respuesta, boolean respondida, String fuenteLog, String derivadaA) {}

    @Transactional
    public Respuesta consultar(String preguntaOriginal, UsuarioAutenticado u) {
        String pregunta = preguntaOriginal.trim().replaceAll("\\s+", " ");
        LocalDateTime ahora = LocalDateTime.now();
        if (consultas.countByUsuarioIdAndCreadaEnAfter(u.id(), ahora.minusMinutes(1))
                >= props.asistente().maxConsultasPorMinuto()) {
            throw ApiException.demasiadas("Has hecho muchas consultas seguidas. Espera un momento.");
        }

        List<Procedimiento> todos = conocimiento.todosLosProcedimientos();
        NlpModels.Analisis a = analizar(pregunta, todos);

        Resultado r = switch (a.intencion()) {
            case "SALUDO" -> MotorBasico.normalizar(pregunta).matches(".*\\b(gracias|ok|perfecto|listo|genial|entendido)\\b.*")
                    && !MotorBasico.normalizar(pregunta).matches(".*\\b(hola|buenos|buenas)\\b.*")
                    ? cortesia(u, a) : ayuda(u, a);
            case "PEDIDO" -> pedido(u, a);
            case "INCIDENCIA" -> responsable(u, a, todos);
            default -> procedimiento(u, a, todos);
        };

        consultas.save(new Consulta(usuarios.getReferenceById(u.id()), recortar(pregunta, 500),
                r.respuesta().tipo(), r.respondida(), redondear(a.confianza()), recortar(r.fuenteLog(), 150),
                recortar(r.derivadaA(), 120), a.modo(), ahora));
        return soloOperarioReporta(r.respuesta(), u);
    }

    /** Solo el operario comunica incidencias desde el chat; supervisor y planeamiento reciben el responsable (RF03). */
    private static Respuesta soloOperarioReporta(Respuesta x, UsuarioAutenticado u) {
        if (u.esOperario() || !x.puedeReportarIncidencia()) return x;
        return new Respuesta(x.tipo(), x.mensaje(), x.confianza(), x.fuente(), x.procedimiento(), x.pedido(),
                x.responsable(), x.sugerencias(), false, x.areaCodigo(), x.tipoIncidencia(), x.modo(), x.aviso());
    }

    private NlpModels.Analisis analizar(String pregunta, List<Procedimiento> todos) {
        var req = new NlpModels.AnalisisRequest(pregunta,
                todos.stream().map(p -> new NlpModels.Documento(p.getId(), p.textoIndexable())).toList());
        NlpModels.Analisis a;
        try {
            a = nlp.analizar(req).conModo("IA");
        } catch (Exception e) {
            log.warn("Servicio Python no disponible; se usa motor basico. Motivo: {}", e.getMessage());
            a = MotorBasico.analizar(req);
        }
        if (a.resultados() == null) {
            a = new NlpModels.Analisis(a.intencion(), a.codigoPedido(), a.areaDetectada(), a.tipoIncidencia(),
                    List.of(), a.confianza(), a.modo());
        }
        return a;
    }

    // ---------------------------------------------------------------- PROCEDIMIENTOS (RF01)
    private Resultado procedimiento(UsuarioAutenticado u, NlpModels.Analisis a, List<Procedimiento> todos) {
        Map<Long, Procedimiento> porId = todos.stream().collect(Collectors.toMap(Procedimiento::getId, Function.identity()));
        double umbral = props.nlp().umbralRespuesta();
        double umbralSugerencia = props.nlp().umbralSugerencia();

        List<NlpModels.Resultado> visibles = a.resultados().stream()
                .filter(x -> porId.containsKey(x.id()) && acceso.puedeVer(u, porId.get(x.id()))).toList();
        Optional<NlpModels.Resultado> mejorGlobal = a.resultados().stream().filter(x -> porId.containsKey(x.id())).findFirst();
        String areaContexto = a.areaDetectada() != null ? a.areaDetectada() : u.areaCodigo();

        // 1) Hay un procedimiento visible con confianza suficiente
        if (!visibles.isEmpty() && visibles.get(0).score() >= umbral) {
            Procedimiento p = porId.get(visibles.get(0).id());
            TipoIncidencia tipo = tipo(a.tipoIncidencia()).orElse(tipoPorCategoria(p.getCategoria()));
            String areaResp = p.getArea() != null ? p.getArea().getCodigo() : areaContexto;
            Optional<Responsable> resp = tipo == null ? Optional.empty() : conocimiento.responsable(areaResp, tipo);
            String mensaje = (u.esOperario() ? "Esto es lo que debes hacer: " : "Procedimiento aplicable: ")
                    + p.getTitulo() + "."
                    + resp.map(x -> " Si necesitas apoyo, avisa a " + x.getCargo() + " (" + x.getNombre() + ").").orElse("");
            Respuesta resp1 = new Respuesta("PROCEDIMIENTO", mensaje, redondear(visibles.get(0).score()),
                    new Fuente(p.getCodigo() + " · " + p.getFuente(), "v" + p.getVersion(), Mapper.fecha(p.getFechaVigencia())),
                    Mapper.procedimiento(p), null, resp.map(Mapper::responsable).orElse(null),
                    relacionados(visibles, porId, p.getId()), true, areaResp, tipo != null ? tipo.name() : null,
                    a.modo(), avisoModo(a));
            return new Resultado(resp1, true, p.getCodigo() + " v" + p.getVersion(), null);
        }

        // 2) Existe, pero pertenece a otro perfil o area (RNF02): no se revela el contenido
        if (mejorGlobal.isPresent() && mejorGlobal.get().score() >= umbral) {
            Optional<Responsable> resp = conocimiento.responsable(areaContexto, TipoIncidencia.CONSULTA_GENERAL);
            String derivada = resp.map(x -> x.getCargo() + " - " + x.getNombre()).orElse("Jefe de Producción - Anexo 200");
            Respuesta r = new Respuesta("RESTRINGIDO",
                    "Esa información corresponde a otro perfil o a otra área, por eso no puedo mostrártela. "
                            + "Consulta con " + derivada + ".",
                    null, null, null, null, resp.map(Mapper::responsable).orElse(null),
                    sugerenciasPorRol(u), false, areaContexto, TipoIncidencia.CONSULTA_GENERAL.name(), a.modo(), avisoModo(a));
            return new Resultado(r, true, "Restringido por perfil", derivada);
        }

        // 3) Coincidencias debiles: se pide aclaracion en lugar de adivinar
        List<String> opciones = visibles.stream().filter(x -> x.score() >= umbralSugerencia).limit(3)
                .map(x -> porId.get(x.id()).getTitulo()).toList();
        if (!opciones.isEmpty()) {
            Respuesta r = new Respuesta("ACLARACION",
                    "No estoy seguro de qué procedimiento necesitas. ¿Te refieres a alguno de estos?",
                    redondear(visibles.get(0).score()), null, null, null, null, opciones, false, areaContexto, null,
                    a.modo(), avisoModo(a));
            return new Resultado(r, false, null, null);
        }

        // 4) Sin informacion: se reconoce y se deriva (RF05 / RN02)
        return sinRespuesta(u, a, areaContexto,
                "No tengo información confiable para responder eso. Para no darte una respuesta sin sustento, ");
    }

    // ---------------------------------------------------------------- PEDIDOS (RF02)
    private Resultado pedido(UsuarioAutenticado u, NlpModels.Analisis a) {
        if (a.codigoPedido() == null) {
            Respuesta r = new Respuesta("AYUDA", "¿Qué pedido quieres consultar? Escribe su código, por ejemplo: «pedido 9090».",
                    null, null, null, null, null, List.of("¿En qué proceso se encuentra el pedido 9090?"),
                    false, null, null, a.modo(), avisoModo(a));
            return new Resultado(r, true, null, null);
        }
        Optional<PedidoDtos.PedidoVista> vista = pedidoService.buscarVista(a.codigoPedido(), u);
        if (vista.isEmpty()) {
            Respuesta r = new Respuesta("SIN_RESPUESTA",
                    "No encontré el pedido " + a.codigoPedido() + " en el control de piso. Verifica el código; "
                            + "si es correcto, consulta con Planeamiento (Anexo 230).",
                    null, new Fuente("MES simulado - Control de Piso", null, null), null, null, null,
                    List.of(), false, null, null, a.modo(), avisoModo(a));
            return new Resultado(r, false, "MES simulado - Control de Piso", "Planeamiento - Anexo 230");
        }
        PedidoDtos.PedidoVista p = vista.get();
        StringBuilder m = new StringBuilder();
        if (u.esOperario()) {
            m.append(mensajeOperario(p, u.areaCodigo()));
        } else if ("Terminado".equals(p.etapaActual())) {
            m.append("El pedido ").append(p.codigo()).append(" ya terminó su producción (100%).");
        } else {
            m.append("El pedido ").append(p.codigo()).append(" está en ").append(p.etapaActual())
                    .append(" con ").append(p.avanceEtapaActual()).append("% de avance.");
            siguienteEtapa(p).ifPresent(sig -> m.append(" ").append(sig.areaNombre()).append(" aún no inicia (0%)."));
        }
        if (!u.esOperario()) {
            m.append(" Entrega: ").append(p.fechaEntrega()).append(".");
            if (p.riesgo() != null && "ALTO".equals(p.riesgo().nivel())) {
                m.append(" ⚠ Riesgo de atraso: ").append(p.riesgo().mensaje());
            } else if (p.riesgo() != null && "MEDIO".equals(p.riesgo().nivel())) {
                m.append(" Atención: ").append(p.riesgo().mensaje());
            }
        }
        Respuesta r = new Respuesta("PEDIDO", m.toString(), 1.0,
                new Fuente(p.fuente(), "Datos al " + p.actualizadoEn(), p.actualizadoEn()),
                null, p, null, List.of(), false, null, null, a.modo(),
                u.esOperario() ? "Vista resumida según tu perfil (Operario)." : avisoModo(a));
        return new Resultado(r, true, p.fuente() + " " + p.actualizadoEn(), null);
    }

    /** Operario: donde esta el pedido y, en palabras simples, que significa para SU area. */
    static String mensajeOperario(PedidoDtos.PedidoVista p, String areaCodigo) {
        if ("Terminado".equals(p.etapaActual())) {
            return "El pedido " + p.codigo() + " ya terminó su producción.";
        }
        String base = "El pedido " + p.codigo() + " está en " + p.etapaActual() + " con " + p.avanceEtapaActual() + "% de avance.";
        return p.etapas().stream().filter(e -> e.areaCodigo().equals(areaCodigo)).findFirst().map(e -> switch (e.estado()) {
            case "EN_PROCESO" -> "El pedido " + p.codigo() + " está en tu área (" + e.areaNombre() + ") con " + e.avance() + "% de avance.";
            case "COMPLETADO" -> base + " En tu área (" + e.areaNombre() + ") ya está completado.";
            default -> base + " Todavía no llega a tu área (" + e.areaNombre() + ").";
        }).orElse(base);
    }

    private Optional<PedidoDtos.Etapa> siguienteEtapa(PedidoDtos.PedidoVista p) {
        List<PedidoDtos.Etapa> e = p.etapas();
        for (int i = 0; i < e.size() - 1; i++) {
            if (e.get(i).areaNombre().equals(p.etapaActual()) && e.get(i + 1).avance() == 0
                    && e.get(i + 1).orden() == e.get(i).orden() + 1) {
                return Optional.of(e.get(i + 1));
            }
        }
        return Optional.empty();
    }

    // ---------------------------------------------------------------- RESPONSABLES (RF03)
    private Resultado responsable(UsuarioAutenticado u, NlpModels.Analisis a, List<Procedimiento> todos) {
        String area = a.areaDetectada() != null ? a.areaDetectada() : u.areaCodigo();
        if (area == null) {
            Respuesta r = new Respuesta("AYUDA", "¿En qué área ocurre la incidencia? Así te indico al responsable correcto.",
                    null, null, null, null, null,
                    List.of("¿A quién aviso por una falla de máquina en Tintorería?",
                            "¿Quién atiende un problema de calidad en Costura?",
                            "¿A quién reporto una desviación de proceso en Corte?"),
                    false, null, null, a.modo(), avisoModo(a));
            return new Resultado(r, true, null, null);
        }
        TipoIncidencia tipo = tipo(a.tipoIncidencia()).orElse(TipoIncidencia.CONSULTA_GENERAL);
        Optional<Responsable> resp = conocimiento.responsable(area, tipo);
        if (resp.isEmpty()) {
            return sinRespuesta(u, a, area, "No encontré un responsable registrado para ese caso. ");
        }
        Responsable x = resp.get();
        String mensaje = "Para " + x.getTipoIncidencia().getEtiqueta().toLowerCase(Locale.ROOT) + " en "
                + x.getArea().getNombre() + ", comunica a " + x.getCargo() + ": " + x.getNombre() + " (" + x.getContacto()
                + "). Si no responde, escala a: " + x.getEscalamiento() + ".";

        // Procedimiento relacionado, solo si es visible para el perfil y la confianza alcanza
        Map<Long, Procedimiento> porId = todos.stream().collect(Collectors.toMap(Procedimiento::getId, Function.identity()));
        var proc = a.resultados().stream()
                .filter(r -> r.score() >= props.nlp().umbralRespuesta() && porId.containsKey(r.id())
                        && acceso.puedeVer(u, porId.get(r.id())))
                .findFirst().map(r -> Mapper.procedimiento(porId.get(r.id()))).orElse(null);

        Respuesta r = new Respuesta("RESPONSABLE", mensaje, redondear(a.confianza()),
                new Fuente("Matriz de responsables", "v" + x.getVersion(), Mapper.fecha(x.getFechaVigencia())),
                proc, null, Mapper.responsable(x), List.of(), true, area, tipo.name(), a.modo(), avisoModo(a));
        return new Resultado(r, true, "Matriz de responsables v" + x.getVersion(), null);
    }

    // ---------------------------------------------------------------- SIN RESPUESTA (RF05)
    private Resultado sinRespuesta(UsuarioAutenticado u, NlpModels.Analisis a, String area, String inicio) {
        Optional<Responsable> resp = conocimiento.responsable(area, TipoIncidencia.CONSULTA_GENERAL);
        String derivada = resp.map(x -> x.getCargo() + " - " + x.getNombre()).orElse("Jefe de Producción - Anexo 200");
        String contacto = resp.map(x -> " (" + x.getContacto() + ")").orElse("");
        Respuesta r = new Respuesta("SIN_RESPUESTA",
                inicio + "te derivo con " + derivada + contacto + ". Tu consulta quedó registrada para mejorar la base de conocimiento.",
                redondear(a.confianza()), null, null, null, resp.map(Mapper::responsable).orElse(null),
                sugerenciasPorRol(u), true, area, TipoIncidencia.CONSULTA_GENERAL.name(), a.modo(), avisoModo(a));
        return new Resultado(r, false, null, derivada);
    }

    // ---------------------------------------------------------------- AYUDA
    private Resultado ayuda(UsuarioAutenticado u, NlpModels.Analisis a) {
        String nombre = u.nombre() != null ? u.nombre().split(" ")[0] : "";
        String mensaje = switch (u.rol()) {
            case OPERARIO -> "Hola " + nombre + ". Puedo decirte qué hacer ante un problema en tu proceso, "
                    + "a quién avisar y en qué etapa va un pedido. Pregúntame como le preguntarías a tu supervisor.";
            case SUPERVISOR -> "Hola " + nombre + ". Puedo mostrarte procedimientos, el avance de los pedidos "
                    + "y el responsable de cada incidencia según la matriz.";
            case PLANEAMIENTO -> "Hola " + nombre + ". Puedo darte el estado y el riesgo de entrega de cualquier pedido, "
                    + "además de procedimientos y responsables por área.";
        };
        Respuesta r = new Respuesta("AYUDA", mensaje, null, null, null, null, null, sugerenciasPorRol(u), false,
                null, null, a.modo(), avisoModo(a));
        return new Resultado(r, true, null, null);
    }

    private Resultado cortesia(UsuarioAutenticado u, NlpModels.Analisis a) {
        Respuesta r = new Respuesta("AYUDA", "Con gusto. Si necesitas algo más, aquí estoy.", null, null, null, null, null,
                sugerenciasPorRol(u), false, null, null, a.modo(), avisoModo(a));
        return new Resultado(r, true, null, null);
    }

    /** Preguntas sugeridas segun el rol y el area: cada persona ve ejemplos de su propio trabajo. */
    static final Map<String, List<String>> SUGERENCIAS_OPERARIO = Map.of(
            "TEJ", List.of("¿Qué hago si se rompen mucho los hilos en el telar?", "¿Cómo hago el cambio de lote de hilo?", "¿Dónde está el pedido 9093?"),
            "TIN", List.of("¿Qué hago si la curva de temperatura se desvía?", "¿A quién aviso si falla mi máquina?", "¿Dónde está el pedido 9091?"),
            "COR", List.of("¿Qué hago si la cuchilla no corta bien?", "¿Cómo hago el tendido de la tela?", "¿Dónde está el pedido 9090?"),
            "COS", List.of("¿Qué hago si se rompe la aguja?", "¿A quién aviso si mi máquina falla?", "¿Dónde está el pedido 9092?"),
            "ACA", List.of("¿Qué hago si encuentro una mancha en la prenda?", "¿Cómo se vaporiza y plancha?", "¿Dónde está el pedido 9094?"),
            "EMP", List.of("¿Cómo empaco un pedido de exportación?", "¿Qué hago si faltan cajas en el despacho?", "¿Dónde está el pedido 9095?"));

    static final Map<String, List<String>> SUGERENCIAS_SUPERVISOR = Map.of(
            "TEJ", List.of("¿Cómo va el pedido 9093?", "¿Cuándo libero un rollo de tela con defectos?", "¿Quién atiende una falla de máquina en Tejeduría?"),
            "TIN", List.of("¿Cómo va el pedido 9091?", "¿Qué hago si el tono del lote sale diferente?", "¿Quién atiende una falla de máquina en Tintorería?"),
            "COR", List.of("¿Cómo va el pedido 9090?", "¿Cómo apruebo el trazo y el consumo de tela?", "¿Quién atiende una falla de máquina en Corte?"),
            "COS", List.of("¿Cómo va el pedido 9092?", "¿Cómo hago el rebalanceo de la línea de costura?", "¿Quién atiende una falla de máquina en Costura?"),
            "ACA", List.of("¿Cómo va el pedido 9094?", "¿Qué hago con las prendas de segunda y reproceso?", "¿Quién responde por calidad en Acabado?"),
            "EMP", List.of("¿Cómo va el pedido 9095?", "¿Cómo autorizo el despacho de un pedido?", "¿Quién responde por calidad en Empaque?"));

    public List<String> sugerenciasPorRol(UsuarioAutenticado u) {
        return switch (u.rol()) {
            case OPERARIO -> SUGERENCIAS_OPERARIO.getOrDefault(u.areaCodigo(), SUGERENCIAS_OPERARIO.get("TIN"));
            case SUPERVISOR -> SUGERENCIAS_SUPERVISOR.getOrDefault(u.areaCodigo(), SUGERENCIAS_SUPERVISOR.get("TIN"));
            case PLANEAMIENTO -> List.of("¿En qué proceso se encuentra el pedido 9090?",
                    "¿Cómo reprogramo la fecha de entrega de un pedido?", "¿Quién responde por calidad en Tintorería?");
        };
    }

    // ---------------------------------------------------------------- utilidades
    private List<String> relacionados(List<NlpModels.Resultado> visibles, Map<Long, Procedimiento> porId, Long excluir) {
        return visibles.stream().filter(x -> !x.id().equals(excluir) && x.score() >= props.nlp().umbralRespuesta())
                .limit(2).map(x -> porId.get(x.id()).getTitulo()).toList();
    }

    private static Optional<TipoIncidencia> tipo(String valor) {
        if (valor == null) return Optional.empty();
        try {
            return Optional.of(TipoIncidencia.valueOf(valor));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private static TipoIncidencia tipoPorCategoria(String categoria) {
        return tipo(categoria).orElse(null); // DESVIACION_PROCESO, FALLA_MAQUINA, CALIDAD, SEGURIDAD, MATERIAL
    }

    private static String avisoModo(NlpModels.Analisis a) {
        return "BASICO".equals(a.modo()) ? "Motor inteligente no disponible: se usó la búsqueda básica." : null;
    }

    private static Double redondear(double v) {
        return Math.round(v * 100) / 100.0;
    }

    private static String recortar(String s, int max) {
        return s == null ? null : (s.length() <= max ? s : s.substring(0, max));
    }
}

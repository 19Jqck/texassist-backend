package pe.textil.texassist.nlp;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Motor de respaldo en Java (modo BASICO). Se usa si el servicio Python no responde,
 * para que el asistente nunca deje de funcionar. Logica pura: facil de probar con JUnit.
 */
public final class MotorBasico {

    private MotorBasico() {}

    private static final Pattern CODIGO_PEDIDO = Pattern.compile("\\b(?:ped(?:ido)?[-\\s#]*)?(\\d{4,6})\\b");

    private static final Set<String> STOP = Set.of(
            "el", "la", "los", "las", "un", "una", "unos", "unas", "de", "del", "al", "a", "en", "y", "o", "que",
            "se", "si", "me", "mi", "mis", "tu", "su", "por", "para", "con", "sin", "es", "esta", "estan", "hay",
            "lo", "le", "les", "como", "cual", "cuales", "donde", "cuando", "debo", "hago", "hacer", "puedo",
            "tengo", "esto", "eso", "este", "ese", "muy", "mas", "pero", "ya", "no", "favor", "hola", "quiero",
            "saber", "necesito", "ayuda", "qu", "pasa", "ocurre", "sucede");

    private static final Map<String, List<String>> AREAS = new LinkedHashMap<>();
    private static final Map<String, List<String>> TIPOS = new LinkedHashMap<>();

    static {
        AREAS.put("TIN", List.of("tintoreria", "tenido", "tinte", "color", "curva", "colorante", "jet", "barca"));
        AREAS.put("TEJ", List.of("tejeduria", "telar", "tejido", "tejer", "hilo"));
        AREAS.put("COR", List.of("corte", "cortar", "cortadora", "cuchilla", "tendido", "trazo"));
        AREAS.put("COS", List.of("costura", "coser", "aguja", "puntada", "remalladora", "recubridora", "cosido"));
        AREAS.put("ACA", List.of("acabado", "plancha", "planchado", "vaporizado", "mancha"));
        AREAS.put("EMP", List.of("empaque", "empacar", "embalaje", "caja", "etiquetado", "despacho"));

        TIPOS.put("SEGURIDAD", List.of("accidente", "herido", "herida", "lesion", "derrame", "incendio", "fuego",
                "humo", "quimico", "sangre", "emergencia"));
        TIPOS.put("DESVIACION_PROCESO", List.of("desviacion", "desvia", "curva", "temperatura", "receta", "fuera de rango"));
        TIPOS.put("FALLA_MAQUINA", List.of("falla", "malogro", "malograda", "averia", "rota", "rompio", "rotura",
                "no funciona", "maquina", "salta", "atasca", "cuchilla", "aguja"));
        TIPOS.put("CALIDAD", List.of("calidad", "defecto", "mancha", "tono", "medida", "medidas", "reproceso", "segunda"));
        TIPOS.put("MATERIAL", List.of("material", "insumo", "falta hilo", "lote de hilo", "stock", "faltante"));
    }

    private static final List<String> PALABRAS_RESPONSABLE = List.of(
            "quien", "a quien", "responsable", "avisar", "aviso", "contacto", "comunicar", "reportar", "llamar",
            "encargado", "notificar");
    private static final List<String> PALABRAS_COMO = List.of(
            "que hago", "que debo", "como", "pasos", "procedimiento", "instructivo", "que hacer");
    private static final List<String> CONTEXTO_INCIDENCIA = List.of(
            "incidencia", "problema", "falla", "incidente", "emergencia", "accidente");
    private static final List<String> ESTADO_PEDIDO = List.of(
            "donde", "estado", "avance", "va", "proceso", "etapa", "ubicacion", "en que", "listo", "termino");
    private static final List<String> SALUDOS = List.of(
            "hola", "buenos dias", "buenas tardes", "buenas noches", "ayuda", "que puedes hacer", "menu", "gracias");
    private static final Set<String> CORTESIA = Set.of(
            "gracias", "ok", "okey", "perfecto", "listo", "genial", "entendido", "vale", "excelente", "chevere", "bien",
            "muchas", "muchisimas", "mil");

    public static String normalizar(String texto) {
        if (texto == null) return "";
        String sinTildes = Normalizer.normalize(texto.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
    }

    public static List<String> tokens(String texto) {
        List<String> res = new ArrayList<>();
        for (String t : normalizar(texto).split(" ")) {
            if (t.length() > 2 && !STOP.contains(t)) res.add(t);
        }
        return res;
    }

    public static Optional<String> codigoPedido(String pregunta) {
        Matcher m = CODIGO_PEDIDO.matcher(normalizar(pregunta));
        return m.find() ? Optional.of(m.group(1)) : Optional.empty();
    }

    public static Optional<String> detectarArea(String pregunta) {
        return detectar(normalizar(pregunta), AREAS);
    }

    public static Optional<String> detectarTipo(String pregunta) {
        return detectar(normalizar(pregunta), TIPOS);
    }

    private static Optional<String> detectar(String texto, Map<String, List<String>> mapa) {
        String conEspacios = " " + texto + " ";
        for (var e : mapa.entrySet()) {
            for (String palabra : e.getValue()) {
                if (conEspacios.contains(" " + palabra + " ")) return Optional.of(e.getKey());
            }
        }
        return Optional.empty();
    }

    private static boolean contieneAlguna(String texto, List<String> frases) {
        String t = " " + texto + " ";
        return frases.stream().anyMatch(f -> t.contains(" " + f + " "));
    }

    public static String detectarIntencion(String pregunta) {
        String n = normalizar(pregunta);
        if (codigoPedido(pregunta).isPresent()) return "PEDIDO";
        if (n.contains("pedido") && contieneAlguna(n, ESTADO_PEDIDO) && !contieneAlguna(n, PALABRAS_COMO)) return "PEDIDO";
        if (tokens(pregunta).isEmpty() || (contieneAlguna(n, SALUDOS) && n.split(" ").length <= 4)) return "SALUDO";
        if (n.split(" ").length <= 8 && tokens(pregunta).stream().allMatch(CORTESIA::contains)
                && Arrays.stream(n.split(" ")).anyMatch(CORTESIA::contains)) return "SALUDO";
        boolean sobrePlanta = detectarArea(pregunta).isPresent() || detectarTipo(pregunta).isPresent()
                || contieneAlguna(n, CONTEXTO_INCIDENCIA);
        if (contieneAlguna(n, PALABRAS_RESPONSABLE) && !contieneAlguna(n, PALABRAS_COMO) && sobrePlanta) return "INCIDENCIA";
        return "PROCEDIMIENTO";
    }

    private static final List<String> SUFIJOS = List.of("aciones", "iciones", "amiento", "imiento", "acion", "icion",
            "adora", "adoras", "mente", "ando", "iendo", "ados", "idas", "idos", "adas", "ado", "ido", "ada", "ida",
            "ces", "es", "as", "os", "ar", "er", "ir", "io", "a", "e", "o", "s");

    /** Stemming ligero en espanol (mismo criterio que el servicio Python). */
    static String raiz(String t) {
        for (String suf : SUFIJOS) {
            if (t.endsWith(suf) && t.length() - suf.length() >= 4) {
                t = t.substring(0, t.length() - suf.length());
                break;
            }
        }
        return t.length() > 6 ? t.substring(0, 6) : t;
    }

    /** Proporcion de terminos de la pregunta presentes en el documento (comparando raices). */
    public static double similitud(String pregunta, String documento) {
        List<String> q = tokens(pregunta);
        if (q.isEmpty()) return 0;
        Set<String> raicesDoc = new HashSet<>();
        for (String t : tokens(documento)) raicesDoc.add(raiz(t));
        long coincidencias = q.stream().filter(t -> raicesDoc.contains(raiz(t))).count();
        return (double) coincidencias / q.size();
    }

    public static NlpModels.Analisis analizar(NlpModels.AnalisisRequest req) {
        String pregunta = req.pregunta();
        List<NlpModels.Resultado> resultados = req.documentos().stream()
                .map(d -> new NlpModels.Resultado(d.id(), Math.round(similitud(pregunta, d.texto()) * 1000) / 1000.0))
                .filter(r -> r.score() > 0)
                .sorted(Comparator.comparingDouble(NlpModels.Resultado::score).reversed())
                .limit(5)
                .toList();
        double confianza = resultados.isEmpty() ? 0 : resultados.get(0).score() * 0.9; // modo basico: mas conservador
        return new NlpModels.Analisis(
                detectarIntencion(pregunta),
                codigoPedido(pregunta).orElse(null),
                detectarArea(pregunta).orElse(null),
                detectarTipo(pregunta).orElse(null),
                resultados,
                confianza,
                "BASICO");
    }
}

package pe.textil.texassist.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pe.textil.texassist.dto.PedidoDtos;
import pe.textil.texassist.model.EstadoIncidencia;
import pe.textil.texassist.model.Incidencia;
import pe.textil.texassist.model.Pedido;
import pe.textil.texassist.model.PedidoEtapa;
import pe.textil.texassist.model.TipoIncidencia;
import pe.textil.texassist.repository.IncidenciaRepository;
import pe.textil.texassist.nlp.NlpClient;
import pe.textil.texassist.nlp.NlpModels;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Alerta de riesgo de entrega. La calcula el servicio Python; si no responde,
 * se usa la misma formula aqui (respaldo) para que la alerta nunca falte.
 */
@Service
public class RiesgoService {

    private static final Logger log = LoggerFactory.getLogger(RiesgoService.class);
    /** Dias estandar de trabajo por etapa (datos simulados de capacidad). */
    static final Map<String, Double> DIAS_ETAPA = Map.of(
            "TEJ", 2.0, "TIN", 2.0, "COR", 1.0, "COS", 3.0, "ACA", 1.0, "EMP", 1.0);

    /** Incidencias que detienen la produccion de la etapa (las de calidad, seguridad o consulta no). */
    static final Set<TipoIncidencia> BLOQUEANTES = EnumSet.of(
            TipoIncidencia.FALLA_MAQUINA, TipoIncidencia.DESVIACION_PROCESO, TipoIncidencia.MATERIAL);

    private final NlpClient nlp;
    private final IncidenciaRepository incidencias;

    public RiesgoService(NlpClient nlp, IncidenciaRepository incidencias) {
        this.nlp = nlp;
        this.incidencias = incidencias;
    }

    public Map<String, PedidoDtos.Riesgo> evaluar(List<Pedido> pedidos, LocalDate hoy) {
        NlpModels.RiesgoRequest req = new NlpModels.RiesgoRequest(hoy.toString(), pedidos.stream()
                .map(p -> new NlpModels.PedidoRiesgo(p.getCodigo(), p.getFechaEntrega().toString(),
                        p.etapasOrdenadas().stream()
                                .map(e -> new NlpModels.EtapaRiesgo(e.getArea().getCodigo(), e.getArea().getOrden(), e.getAvance()))
                                .toList()))
                .toList());
        List<NlpModels.RiesgoResultado> resultados;
        try {
            resultados = nlp.riesgo(req);
        } catch (Exception e) {
            log.warn("Servicio Python no disponible para riesgo; se usa calculo local. Motivo: {}", e.getMessage());
            resultados = req.pedidos().stream().map(p -> calcularLocal(p, hoy)).toList();
        }
        Map<String, PedidoDtos.Riesgo> mapa = new HashMap<>();
        for (NlpModels.RiesgoResultado r : resultados) {
            mapa.put(r.codigo(), new PedidoDtos.Riesgo(r.nivel(), r.mensaje(), r.diasNecesarios(),
                    r.diasDisponibles(), r.fechaEstimadaFin()));
        }
        ajustarPorIncidencias(pedidos, mapa);
        return mapa;
    }

    /**
     * Una falla abierta en la etapa donde esta el pedido no cambia su % de avance (lo producido no se pierde),
     * pero lo detiene: el riesgo sube un nivel y la alerta dice por que. Solo cruza datos; no modifica nada.
     * Al cerrar la incidencia, el riesgo vuelve a su calculo normal.
     */
    private void ajustarPorIncidencias(List<Pedido> pedidos, Map<String, PedidoDtos.Riesgo> mapa) {
        if (pedidos.isEmpty()) return;
        List<Incidencia> abiertas = incidencias.findByEstadoNotAndPedidoCodigoIn(EstadoIncidencia.CERRADA,
                pedidos.stream().map(Pedido::getCodigo).toList());
        for (Pedido p : pedidos) {
            Optional<PedidoEtapa> actual = p.etapaActual();
            if (actual.isEmpty()) continue;
            String area = actual.get().getArea().getCodigo();
            abiertas.stream()
                    .filter(i -> p.getCodigo().equals(i.getPedidoCodigo()) && BLOQUEANTES.contains(i.getTipo())
                            && i.getArea().getCodigo().equals(area))
                    .findFirst()
                    .ifPresent(i -> mapa.computeIfPresent(p.getCodigo(), (k, r) -> ajustar(r, i.getCodigo(),
                            i.getArea().getNombre(), i.getTipo().getEtiqueta())));
        }
    }

    static PedidoDtos.Riesgo ajustar(PedidoDtos.Riesgo r, String incidencia, String areaNombre, String tipo) {
        if ("COMPLETADO".equals(r.nivel())) return r;
        String nivel = switch (r.nivel()) {
            case "BAJO" -> "MEDIO";
            default -> "ALTO";
        };
        String mensaje = "Incidencia abierta " + incidencia + " en " + areaNombre + " (" + tipo.toLowerCase(Locale.ROOT)
                + "): el pedido está detenido y puede retrasar la entrega. " + r.mensaje();
        return new PedidoDtos.Riesgo(nivel, mensaje, r.diasNecesarios(), r.diasDisponibles(), r.fechaEstimadaFin());
    }

    /** Misma formula que el servicio Python (ver texassist-python/app/riesgo.py). */
    static NlpModels.RiesgoResultado calcularLocal(NlpModels.PedidoRiesgo p, LocalDate hoy) {
        double necesarios = p.etapas().stream()
                .mapToDouble(e -> DIAS_ETAPA.getOrDefault(e.area(), 1.0) * (100 - e.avance()) / 100.0)
                .sum();
        necesarios = Math.round(necesarios * 10) / 10.0;
        LocalDate entrega = LocalDate.parse(p.fechaEntrega());
        long disponibles = ChronoUnit.DAYS.between(hoy, entrega);
        String fin = hoy.plusDays((long) Math.ceil(necesarios)).format(Mapper.FECHA);
        String nivel;
        String mensaje;
        if (necesarios == 0) {
            nivel = "COMPLETADO";
            mensaje = "Producción terminada.";
        } else if (disponibles < 0) {
            nivel = "ALTO";
            mensaje = "Fecha de entrega vencida hace " + Math.abs(disponibles) + " día(s) y aún falta producción.";
        } else if (necesarios > disponibles) {
            nivel = "ALTO";
            mensaje = String.format(Locale.ROOT, "Faltan %.1f días de trabajo y solo quedan %d día(s) para la entrega.",
                    necesarios, disponibles);
        } else if (necesarios > disponibles * 0.8) {
            nivel = "MEDIO";
            mensaje = String.format(Locale.ROOT, "Margen ajustado: %.1f días de trabajo para %d día(s) disponibles.",
                    necesarios, disponibles);
        } else {
            nivel = "BAJO";
            mensaje = "El avance es suficiente para cumplir la fecha de entrega.";
        }
        return new NlpModels.RiesgoResultado(p.codigo(), nivel, mensaje, necesarios, disponibles, fin);
    }
}

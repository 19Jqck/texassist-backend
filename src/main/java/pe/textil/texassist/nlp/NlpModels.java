package pe.textil.texassist.nlp;

import java.util.List;

/** Contratos JSON con el servicio Python (motor de lenguaje natural). */
public final class NlpModels {
    private NlpModels() {}

    public record Documento(Long id, String texto) {}

    public record AnalisisRequest(String pregunta, List<Documento> documentos) {}

    public record Resultado(Long id, double score) {}

    /**
     * intencion: PEDIDO | INCIDENCIA | PROCEDIMIENTO | SALUDO
     * modo: IA (servicio Python) | BASICO (respaldo local en Java)
     */
    public record Analisis(String intencion, String codigoPedido, String areaDetectada, String tipoIncidencia,
                           List<Resultado> resultados, double confianza, String modo) {
        public Analisis conModo(String m) {
            return new Analisis(intencion, codigoPedido, areaDetectada, tipoIncidencia, resultados, confianza, m);
        }
    }

    public record EtapaRiesgo(String area, int orden, int avance) {}

    public record PedidoRiesgo(String codigo, String fechaEntrega, List<EtapaRiesgo> etapas) {}

    public record RiesgoRequest(String hoy, List<PedidoRiesgo> pedidos) {}

    public record RiesgoResultado(String codigo, String nivel, String mensaje, double diasNecesarios,
                                  long diasDisponibles, String fechaEstimadaFin) {}
}

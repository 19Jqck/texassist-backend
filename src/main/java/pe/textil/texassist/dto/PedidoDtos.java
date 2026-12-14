package pe.textil.texassist.dto;


import java.util.List;

public final class PedidoDtos {
    private PedidoDtos() {}

    public record Etapa(String areaCodigo, String areaNombre, int orden, int avance, String estado) {}

    public record Riesgo(String nivel, String mensaje, Double diasNecesarios, Long diasDisponibles,
                         String fechaEstimadaFin) {}

    /**
     * Vista de un pedido filtrada segun el perfil (RNF02).
     * Los campos que el perfil no puede ver se envian como null.
     */
    public record PedidoVista(
            String codigo,
            String producto,
            Integer cantidad,
            String cliente,          // solo PLANEAMIENTO
            String fechaEntrega,     // SUPERVISOR y PLANEAMIENTO
            String prioridad,
            String etapaActual,
            Integer avanceEtapaActual,
            Integer avanceGlobal,
            List<Etapa> etapas,      // todos ven las 6 etapas
            Riesgo riesgo,           // SUPERVISOR y PLANEAMIENTO
            String fuente,
            String actualizadoEn,
            boolean vistaRestringida) {}



}

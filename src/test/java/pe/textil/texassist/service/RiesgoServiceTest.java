package pe.textil.texassist.service;

import org.junit.jupiter.api.Test;
import pe.textil.texassist.nlp.NlpModels;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RiesgoServiceTest {

    private static NlpModels.PedidoRiesgo pedido(String entrega, int actual, int avance) {
        String[] areas = {"TEJ", "TIN", "COR", "COS", "ACA", "EMP"};
        List<NlpModels.EtapaRiesgo> etapas = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            etapas.add(new NlpModels.EtapaRiesgo(areas[i - 1], i, i < actual ? 100 : i == actual ? avance : 0));
        }
        return new NlpModels.PedidoRiesgo("9090", entrega, etapas);
    }

    @Test
    void pedido9090EnCorteAl40EntregaManianaEsRiesgoAlto() {
        var r = RiesgoService.calcularLocal(pedido("2026-12-15", 3, 40), LocalDate.of(2026, 12, 14));
        assertEquals("ALTO", r.nivel());
        assertEquals(5.6, r.diasNecesarios(), 0.001); // 0.6 corte + 3 costura + 1 acabado + 1 empaque
        assertEquals(1, r.diasDisponibles());
    }

    @Test
    void pedidoConHolguraEsRiesgoBajo() {
        var r = RiesgoService.calcularLocal(pedido("2027-01-15", 1, 10), LocalDate.of(2026, 12, 14));
        assertEquals("BAJO", r.nivel());
    }

    @Test
    void pedidoTerminadoNoTieneRiesgo() {
        var r = RiesgoService.calcularLocal(pedido("2026-12-12", 7, 100), LocalDate.of(2026, 12, 14));
        assertEquals("COMPLETADO", r.nivel());
    }

    @Test
    void pedidoVencidoConProduccionPendienteEsAlto() {
        var r = RiesgoService.calcularLocal(pedido("2026-12-10", 5, 50), LocalDate.of(2026, 12, 14));
        assertEquals("ALTO", r.nivel());
        assertTrue(r.mensaje().contains("vencida"));
    }

    @Test
    void incidenciaAbiertaEnLaEtapaActualSubeElRiesgoUnNivel() {
        var bajo = new pe.textil.texassist.dto.PedidoDtos.Riesgo("BAJO", "El avance es suficiente.", 6.7, 14L, "21/12/2026");
        var r = RiesgoService.ajustar(bajo, "INC-20261214-001", "Tintorería", "Desviación de proceso");
        assertEquals("MEDIO", r.nivel());
        assertTrue(r.mensaje().startsWith("Incidencia abierta INC-20261214-001 en Tintorería"));
        assertEquals("ALTO", RiesgoService.ajustar(r, "INC-1", "Tintorería", "Falla de máquina").nivel());
        var hecho = new pe.textil.texassist.dto.PedidoDtos.Riesgo("COMPLETADO", "Producción terminada.", 0.0, 3L, "14/12/2026");
        assertEquals("COMPLETADO", RiesgoService.ajustar(hecho, "INC-1", "Empaque", "Falla de máquina").nivel());
    }
}

package pe.textil.texassist.service;

import org.junit.jupiter.api.Test;
import pe.textil.texassist.exception.ApiException;
import pe.textil.texassist.simulador.SimuladorService;

import java.time.LocalDate;
import java.util.List;
import pe.textil.texassist.model.PedidoEtapa;

import static org.junit.jupiter.api.Assertions.*;

/** El simulador del MES respeta la secuencia productiva (datos coherentes, como pidio la ponente). */
class SimuladorSecuenciaTest {

    private final List<PedidoEtapa> etapas = Fixtures.pedido("9090", 3, 40, LocalDate.of(2026, 12, 15)).etapasOrdenadas(); // Corte al 40 %

    @Test
    void costuraNoAvanzaSiCorteNoTermino() {
        assertThrows(ApiException.class, () -> SimuladorService.validarSecuencia(etapas, 3, 10));
    }

    @Test
    void corteSiPuedeAvanzar() {
        assertDoesNotThrow(() -> SimuladorService.validarSecuencia(etapas, 2, 80));
    }

    @Test
    void tintoreriaNoPuedeBajarSiCorteYaEmpezo() {
        assertThrows(ApiException.class, () -> SimuladorService.validarSecuencia(etapas, 1, 90));
    }
}

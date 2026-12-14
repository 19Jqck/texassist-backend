package pe.textil.texassist.nlp;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Motor de respaldo: debe entender lo esencial aunque el servicio Python este apagado. */
class MotorBasicoTest {

    @Test
    void detectaCodigoDePedido() {
        assertEquals("9090", MotorBasico.codigoPedido("¿En qué proceso se encuentra el pedido 9090?").orElseThrow());
        assertEquals("PEDIDO", MotorBasico.detectarIntencion("¿Dónde está el pedido 9091?"));
    }

    @Test
    void detectaPreguntaPorResponsable() {
        assertEquals("INCIDENCIA", MotorBasico.detectarIntencion("¿A quién aviso si falla la máquina en costura?"));
        assertEquals("COS", MotorBasico.detectarArea("¿A quién aviso si falla la máquina en costura?").orElseThrow());
        assertEquals("FALLA_MAQUINA", MotorBasico.detectarTipo("se malogró la máquina").orElseThrow());
    }

    @Test
    void preguntaDeComoHacerEsProcedimiento() {
        assertEquals("PROCEDIMIENTO", MotorBasico.detectarIntencion("¿Qué hago si la curva de temperatura se desvía?"));
    }

    @Test
    void normalizaTildesYMayusculas() {
        assertEquals("tintoreria curva", MotorBasico.normalizar("¡TINTORERÍA, curva!"));
    }

    @Test
    void rankeaElProcedimientoCorrectoYReconocePreguntaFueraDeDominio() {
        var docs = List.of(
                new NlpModels.Documento(1L, "Desviación de la curva de teñido temperatura grados máquina jet"),
                new NlpModels.Documento(2L, "Rotura de aguja o salto de puntada en máquina de coser"));
        var a = MotorBasico.analizar(new NlpModels.AnalisisRequest("la curva de temperatura se desvía", docs));
        assertEquals(1L, a.resultados().get(0).id());

        var fuera = MotorBasico.analizar(new NlpModels.AnalisisRequest("¿quién ganó el partido de fútbol?", docs));
        assertTrue(fuera.confianza() < 0.15);
    }

    @Test
    void noConfundeIntenciones() {
        assertEquals("PROCEDIMIENTO", MotorBasico.detectarIntencion("¿quién ganó el partido?")); // fuera de planta
        assertEquals("PROCEDIMIENTO", MotorBasico.detectarIntencion("¿cómo empaco un pedido de exportación?"));
    }
}

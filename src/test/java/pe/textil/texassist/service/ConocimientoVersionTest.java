package pe.textil.texassist.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** RF04: cada edicion genera una version nueva. */
class ConocimientoVersionTest {

    @Test
    void incrementaLaVersionMenor() {
        assertEquals("2.2", ConocimientoService.siguienteVersion("2.1"));
        assertEquals("1.10", ConocimientoService.siguienteVersion("1.9"));
        assertEquals("3.1", ConocimientoService.siguienteVersion("3"));
        assertEquals("1.1", ConocimientoService.siguienteVersion("abc"));
    }
}

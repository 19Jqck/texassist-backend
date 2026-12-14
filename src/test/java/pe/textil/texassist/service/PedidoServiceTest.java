package pe.textil.texassist.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.textil.texassist.dto.PedidoDtos;
import pe.textil.texassist.exception.ApiException;
import pe.textil.texassist.model.Pedido;
import pe.textil.texassist.model.Rol;
import pe.textil.texassist.repository.PedidoRepository;
import pe.textil.texassist.security.UsuarioAutenticado;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PedidoServiceTest {

    private PedidoRepository repo;
    private RiesgoService riesgo;
    private PedidoService service;
    private Pedido p9090;

    private final UsuarioAutenticado supCor = new UsuarioAutenticado(9L, "supervisor.cor", "Elena", Rol.SUPERVISOR, "COR");
    private final UsuarioAutenticado operarioTin = new UsuarioAutenticado(1L, "operario.tin", "Luis", Rol.OPERARIO, "TIN");
    private final UsuarioAutenticado planeamiento = new UsuarioAutenticado(5L, "planeamiento", "María", Rol.PLANEAMIENTO, null);

    @BeforeEach
    void setUp() {
        repo = mock(PedidoRepository.class);
        riesgo = mock(RiesgoService.class);
        when(riesgo.evaluar(any(), any())).thenReturn(Map.of());
        service = new PedidoService(repo, riesgo);
        p9090 = Fixtures.pedido("9090", 3, 40, LocalDate.of(2026, 12, 15)); // en Corte al 40 %
        when(repo.findByCodigo("9090")).thenReturn(Optional.of(p9090));
    }




    @Test
    void operarioRecibeVistaRestringida() {
        PedidoDtos.PedidoVista v = service.vista(p9090, operarioTin, null);
        assertTrue(v.vistaRestringida());
        assertNull(v.cliente());
        assertNull(v.fechaEntrega());
        assertNull(v.cantidad());
        assertNull(v.riesgo());
        assertEquals(6, v.etapas().size());   // ve la barra completa del proceso
        assertEquals("El pedido 9090 está en Corte con 40% de avance. En tu área (Tintorería) ya está completado.",
                AsistenteService.mensajeOperario(v, "TIN"));
    }

    @Test
    void planeamientoVeClienteYTodasLasEtapas() {
        PedidoDtos.PedidoVista v = service.vista(p9090, planeamiento, null);
        assertEquals("Cliente Demo", v.cliente());
        assertEquals(6, v.etapas().size());
        assertEquals("Corte", v.etapaActual());
        assertEquals(40, v.avanceEtapaActual());
    }



    @Test
    void supervisorVeSoloLosPedidosQueAunPasanPorSuArea() {
        when(repo.findAllByOrderByFechaEntregaAsc()).thenReturn(java.util.List.of(p9090));
        var supTin = new UsuarioAutenticado(3L, "supervisor.tin", "Carlos", Rol.SUPERVISOR, "TIN");
        assertTrue(service.listar(supTin).isEmpty());           // Tintoreria ya completo el 9090
        assertEquals(1, service.listar(supCor).size());          // Corte lo tiene en proceso
    }
}

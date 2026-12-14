package pe.textil.texassist.service;

import org.junit.jupiter.api.Test;
import pe.textil.texassist.model.Rol;
import pe.textil.texassist.security.UsuarioAutenticado;

import static org.junit.jupiter.api.Assertions.*;

/** RNF02: no mostrar datos fuera del perfil autorizado. */
class AccesoServiceTest {

    private final AccesoService acceso = new AccesoService();
    private final UsuarioAutenticado operarioTin = new UsuarioAutenticado(1L, "operario.tin", "Luis", Rol.OPERARIO, "TIN");
    private final UsuarioAutenticado supervisorTin = new UsuarioAutenticado(3L, "supervisor.tin", "Carlos", Rol.SUPERVISOR, "TIN");

    @Test
    void operarioVeProcedimientoDeSuArea() {
        assertTrue(acceso.puedeVer(operarioTin, Fixtures.procedimiento("POE-TIN-003", Fixtures.area(2), Rol.OPERARIO)));
    }

    @Test
    void operarioVeProcedimientosGenerales() {
        assertTrue(acceso.puedeVer(operarioTin, Fixtures.procedimiento("POE-GEN-001", null, Rol.OPERARIO)));
    }

    @Test
    void operarioNoVeProcedimientoDeOtraArea() {
        assertFalse(acceso.puedeVer(operarioTin, Fixtures.procedimiento("POE-COS-002", Fixtures.area(4), Rol.OPERARIO)));
    }

    @Test
    void operarioNoVeProcedimientoDeSupervisor() {
        assertFalse(acceso.puedeVer(operarioTin, Fixtures.procedimiento("POE-TIN-008", Fixtures.area(2), Rol.SUPERVISOR)));
    }

    @Test
    void supervisorVeProcedimientoDeSupervisorPeroNoDePlaneamiento() {
        assertTrue(acceso.puedeVer(supervisorTin, Fixtures.procedimiento("POE-TIN-008", Fixtures.area(2), Rol.SUPERVISOR)));
        assertFalse(acceso.puedeVer(supervisorTin, Fixtures.procedimiento("POE-PLA-001", null, Rol.PLANEAMIENTO)));
    }

    @Test
    void supervisorNoVeProcedimientosDeOtraArea() {
        assertFalse(acceso.puedeVer(supervisorTin, Fixtures.procedimiento("POE-COS-002", Fixtures.area(4), Rol.OPERARIO)));
    }

    @Test
    void planeamientoVeProcedimientosDeCualquierArea() {
        var plan = new UsuarioAutenticado(5L, "planeamiento", "María", Rol.PLANEAMIENTO, null);
        assertTrue(acceso.puedeVer(plan, Fixtures.procedimiento("POE-COS-002", Fixtures.area(4), Rol.OPERARIO)));
        assertTrue(acceso.puedeVer(plan, Fixtures.procedimiento("POE-PLA-001", null, Rol.PLANEAMIENTO)));
    }
}

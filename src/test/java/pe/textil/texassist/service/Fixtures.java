package pe.textil.texassist.service;

import org.springframework.test.util.ReflectionTestUtils;
import pe.textil.texassist.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Construye entidades de prueba sin base de datos. */
final class Fixtures {
    private Fixtures() {}

    static final String[][] AREAS = {{"TEJ", "Tejeduría"}, {"TIN", "Tintorería"}, {"COR", "Corte"},
            {"COS", "Costura"}, {"ACA", "Acabado"}, {"EMP", "Empaque"}};

    static Area area(int orden) {
        Area a = new Area();
        ReflectionTestUtils.setField(a, "id", (long) orden);
        ReflectionTestUtils.setField(a, "codigo", AREAS[orden - 1][0]);
        ReflectionTestUtils.setField(a, "nombre", AREAS[orden - 1][1]);
        ReflectionTestUtils.setField(a, "orden", orden);
        return a;
    }

    /** Pedido con etapas coherentes: anteriores al 100 %, actual con "avance", siguientes en 0. */
    static Pedido pedido(String codigo, int etapaActual, int avance, LocalDate entrega) {
        Pedido p = new Pedido();
        ReflectionTestUtils.setField(p, "id", 1L);
        ReflectionTestUtils.setField(p, "codigo", codigo);
        ReflectionTestUtils.setField(p, "cliente", "Cliente Demo");
        ReflectionTestUtils.setField(p, "producto", "Polo pima");
        ReflectionTestUtils.setField(p, "cantidad", 1000);
        ReflectionTestUtils.setField(p, "fechaEntrega", entrega);
        ReflectionTestUtils.setField(p, "prioridad", "ALTA");
        ReflectionTestUtils.setField(p, "fuente", "MES simulado");
        ReflectionTestUtils.setField(p, "actualizadoEn", LocalDateTime.of(2026, 12, 14, 9, 30));
        List<PedidoEtapa> etapas = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            PedidoEtapa e = new PedidoEtapa();
            ReflectionTestUtils.setField(e, "id", (long) i);
            ReflectionTestUtils.setField(e, "pedido", p);
            ReflectionTestUtils.setField(e, "area", area(i));
            int av = i < etapaActual ? 100 : i == etapaActual ? avance : 0;
            e.setAvance(av);
            e.setEstado(i < etapaActual ? EstadoEtapa.COMPLETADO : i == etapaActual ? EstadoEtapa.EN_PROCESO : EstadoEtapa.PENDIENTE);
            etapas.add(e);
        }
        ReflectionTestUtils.setField(p, "etapas", etapas);
        return p;
    }

    static Procedimiento procedimiento(String codigo, Area area, Rol rolMinimo) {
        Procedimiento p = new Procedimiento();
        ReflectionTestUtils.setField(p, "id", 1L);
        ReflectionTestUtils.setField(p, "codigo", codigo);
        ReflectionTestUtils.setField(p, "titulo", "Procedimiento " + codigo);
        ReflectionTestUtils.setField(p, "area", area);
        ReflectionTestUtils.setField(p, "rolMinimo", rolMinimo);
        return p;
    }
}

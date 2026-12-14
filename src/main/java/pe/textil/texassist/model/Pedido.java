package pe.textil.texassist.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "pedidos")
public class Pedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 10)
    private String codigo;
    @Column(nullable = false, length = 80)
    private String cliente;
    @Column(nullable = false, length = 100)
    private String producto;
    @Column(nullable = false)
    private Integer cantidad;
    @Column(name = "fecha_entrega", nullable = false)
    private LocalDate fechaEntrega;
    @Column(nullable = false, length = 10)
    private String prioridad;
    @Column(nullable = false, length = 80)
    private String fuente;
    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;
    @OneToMany(mappedBy = "pedido", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<PedidoEtapa> etapas = new ArrayList<>();

    /** Etapas en el orden de la secuencia productiva. */
    public List<PedidoEtapa> etapasOrdenadas() {
        return etapas.stream().sorted(Comparator.comparing(e -> e.getArea().getOrden())).toList();
    }

    /** Etapa en proceso; si no hay ninguna, la primera pendiente; si todo esta completo, vacio. */
    public Optional<PedidoEtapa> etapaActual() {
        List<PedidoEtapa> ordenadas = etapasOrdenadas();
        return ordenadas.stream().filter(e -> e.getEstado() == EstadoEtapa.EN_PROCESO).findFirst()
                .or(() -> ordenadas.stream().filter(e -> e.getEstado() == EstadoEtapa.PENDIENTE).findFirst());
    }

    /** Avance global: promedio del avance de las 6 etapas. */
    public int avanceGlobal() {
        if (etapas.isEmpty()) return 0;
        return (int) Math.round(etapas.stream().mapToInt(PedidoEtapa::getAvance).average().orElse(0));
    }

    /** Solo para el Simulador del MES (demo): en produccion los pedidos vienen del sistema de piso. */
    public static Pedido simulado(String codigo, String cliente, String producto, int cantidad, LocalDate entrega,
                                  String prioridad, List<Area> areas, LocalDateTime ahora) {
        Pedido p = new Pedido();
        p.codigo = codigo;
        p.cliente = cliente;
        p.producto = producto;
        p.cantidad = cantidad;
        p.fechaEntrega = entrega;
        p.prioridad = prioridad;
        p.fuente = "MES simulado - Control de Piso";
        p.actualizadoEn = ahora;
        for (Area a : areas) p.etapas.add(new PedidoEtapa(p, a));
        return p;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) { this.fechaEntrega = fechaEntrega; }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getCliente() { return cliente; }
    public String getProducto() { return producto; }
    public Integer getCantidad() { return cantidad; }
    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public String getPrioridad() { return prioridad; }
    public String getFuente() { return fuente; }
    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(LocalDateTime actualizadoEn) { this.actualizadoEn = actualizadoEn; }
    public List<PedidoEtapa> getEtapas() { return etapas; }
}

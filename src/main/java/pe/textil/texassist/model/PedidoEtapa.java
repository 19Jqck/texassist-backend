package pe.textil.texassist.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pedido_etapas")
public class PedidoEtapa {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "area_id", nullable = false)
    private Area area;
    @Column(nullable = false)
    private Integer avance;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoEtapa estado;

    public PedidoEtapa() {}

    PedidoEtapa(Pedido pedido, Area area) {
        this.pedido = pedido;
        this.area = area;
        this.avance = 0;
        this.estado = EstadoEtapa.PENDIENTE;
    }

    public Long getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public Area getArea() { return area; }
    public Integer getAvance() { return avance; }
    public void setAvance(Integer avance) { this.avance = avance; }
    public EstadoEtapa getEstado() { return estado; }
    public void setEstado(EstadoEtapa estado) { this.estado = estado; }
}

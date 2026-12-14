package pe.textil.texassist.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "incidencias")
public class Incidencia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "area_id", nullable = false)
    private Area area;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private TipoIncidencia tipo;
    @Column(nullable = false, length = 500)
    private String descripcion;
    @Column(name = "pedido_codigo", length = 10)
    private String pedidoCodigo;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reportado_por", nullable = false)
    private Usuario reportadoPor;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "responsable_id")
    private Responsable responsable;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoIncidencia estado = EstadoIncidencia.REPORTADA;
    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "atendida_por")
    private Usuario atendidaPor;
    @Column(name = "atendida_en")
    private LocalDateTime atendidaEn;
    @Column(length = 500)
    private String observacion;

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Area getArea() { return area; }
    public void setArea(Area area) { this.area = area; }
    public TipoIncidencia getTipo() { return tipo; }
    public void setTipo(TipoIncidencia tipo) { this.tipo = tipo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getPedidoCodigo() { return pedidoCodigo; }
    public void setPedidoCodigo(String pedidoCodigo) { this.pedidoCodigo = pedidoCodigo; }
    public Usuario getReportadoPor() { return reportadoPor; }
    public void setReportadoPor(Usuario reportadoPor) { this.reportadoPor = reportadoPor; }
    public Responsable getResponsable() { return responsable; }
    public void setResponsable(Responsable responsable) { this.responsable = responsable; }
    public EstadoIncidencia getEstado() { return estado; }
    public void setEstado(EstadoIncidencia estado) { this.estado = estado; }
    public LocalDateTime getCreadaEn() { return creadaEn; }
    public void setCreadaEn(LocalDateTime creadaEn) { this.creadaEn = creadaEn; }
    public Usuario getAtendidaPor() { return atendidaPor; }
    public void setAtendidaPor(Usuario atendidaPor) { this.atendidaPor = atendidaPor; }
    public LocalDateTime getAtendidaEn() { return atendidaEn; }
    public void setAtendidaEn(LocalDateTime atendidaEn) { this.atendidaEn = atendidaEn; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}

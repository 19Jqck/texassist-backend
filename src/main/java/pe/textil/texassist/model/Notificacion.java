package pe.textil.texassist.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
public class Notificacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(nullable = false, length = 25)
    private String tipo;
    @Column(nullable = false, length = 150)
    private String titulo;
    @Column(nullable = false, length = 500)
    private String detalle;
    @Column(nullable = false, length = 60)
    private String enlace;
    @Column(nullable = false)
    private boolean leida;
    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    public Notificacion() {}

    public Notificacion(Long usuarioId, String tipo, String titulo, String detalle, String enlace) {
        this.usuarioId = usuarioId;
        this.tipo = tipo;
        this.titulo = titulo.length() > 150 ? titulo.substring(0, 150) : titulo;
        this.detalle = detalle.length() > 500 ? detalle.substring(0, 497) + "..." : detalle;
        this.enlace = enlace;
        this.creadaEn = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public String getTipo() { return tipo; }
    public String getTitulo() { return titulo; }
    public String getDetalle() { return detalle; }
    public String getEnlace() { return enlace; }
    public boolean isLeida() { return leida; }
    public void setLeida(boolean leida) { this.leida = leida; }
    public LocalDateTime getCreadaEn() { return creadaEn; }
}

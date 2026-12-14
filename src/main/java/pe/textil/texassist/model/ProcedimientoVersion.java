package pe.textil.texassist.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Copia de una version anterior de un procedimiento: nunca se pierde lo que decia antes. */
@Entity
@Table(name = "procedimiento_versiones")
public class ProcedimientoVersion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "procedimiento_id", nullable = false)
    private Long procedimientoId;
    @Column(nullable = false, length = 10)
    private String version;
    @Column(nullable = false, length = 150)
    private String titulo;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String pasos;
    @Column(name = "palabras_clave", nullable = false, length = 400)
    private String palabrasClave;
    @Column(name = "fecha_vigencia", nullable = false)
    private LocalDate fechaVigencia;
    @Column(name = "reemplazada_por", nullable = false, length = 10)
    private String reemplazadaPor;
    @Column(name = "motivo_cambio", nullable = false, length = 300)
    private String motivoCambio;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "editado_por", nullable = false)
    private Usuario editadoPor;
    @Column(name = "editado_en", nullable = false)
    private LocalDateTime editadoEn;

    public ProcedimientoVersion() {}

    public ProcedimientoVersion(Procedimiento p, String reemplazadaPor, String motivoCambio, Usuario editadoPor) {
        this.procedimientoId = p.getId();
        this.version = p.getVersion();
        this.titulo = p.getTitulo();
        this.pasos = p.getPasos();
        this.palabrasClave = p.getPalabrasClave();
        this.fechaVigencia = p.getFechaVigencia();
        this.reemplazadaPor = reemplazadaPor;
        this.motivoCambio = motivoCambio;
        this.editadoPor = editadoPor;
        this.editadoEn = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getVersion() { return version; }
    public String getTitulo() { return titulo; }
    public String getPasos() { return pasos; }
    public LocalDate getFechaVigencia() { return fechaVigencia; }
    public String getReemplazadaPor() { return reemplazadaPor; }
    public String getMotivoCambio() { return motivoCambio; }
    public Usuario getEditadoPor() { return editadoPor; }
    public LocalDateTime getEditadoEn() { return editadoEn; }
}

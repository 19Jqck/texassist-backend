package pe.textil.texassist.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Bitacora de cada pregunta hecha al asistente (trazabilidad RN01 y vacios de conocimiento RF05). */
@Entity
@Table(name = "consultas")
public class Consulta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @Column(nullable = false, length = 500)
    private String pregunta;
    @Column(nullable = false, length = 20)
    private String intencion;
    @Column(nullable = false)
    private boolean respondida;
    private Double confianza;
    @Column(length = 150)
    private String fuente;
    @Column(name = "derivada_a", length = 120)
    private String derivadaA;
    @Column(nullable = false, length = 10)
    private String modo;
    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    public Consulta() {}

    public Consulta(Usuario usuario, String pregunta, String intencion, boolean respondida, Double confianza,
                    String fuente, String derivadaA, String modo, LocalDateTime creadaEn) {
        this.usuario = usuario;
        this.pregunta = pregunta;
        this.intencion = intencion;
        this.respondida = respondida;
        this.confianza = confianza;
        this.fuente = fuente;
        this.derivadaA = derivadaA;
        this.modo = modo;
        this.creadaEn = creadaEn;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getPregunta() { return pregunta; }
    public String getIntencion() { return intencion; }
    public boolean isRespondida() { return respondida; }
    public Double getConfianza() { return confianza; }
    public String getFuente() { return fuente; }
    public String getDerivadaA() { return derivadaA; }
    public String getModo() { return modo; }
    public LocalDateTime getCreadaEn() { return creadaEn; }
}

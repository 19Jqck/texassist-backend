package pe.textil.texassist.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "procedimientos")
public class Procedimiento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;
    @Column(nullable = false, length = 150)
    private String titulo;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "area_id")
    private Area area; // null = procedimiento general
    @Column(nullable = false, length = 30)
    private String categoria;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String pasos;
    @Column(name = "palabras_clave", nullable = false, length = 400)
    private String palabrasClave;
    @Column(nullable = false, length = 10)
    private String version;
    @Column(name = "fecha_vigencia", nullable = false)
    private LocalDate fechaVigencia;
    @Column(nullable = false, length = 120)
    private String fuente;
    @Enumerated(EnumType.STRING)
    @Column(name = "rol_minimo", nullable = false, length = 15)
    private Rol rolMinimo;

    public Procedimiento() {}

    public Procedimiento(String codigo, String titulo, Area area, String categoria, String pasos, String palabrasClave,
                         String version, LocalDate fechaVigencia, String fuente, Rol rolMinimo) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.area = area;
        this.categoria = categoria;
        this.pasos = pasos;
        this.palabrasClave = palabrasClave;
        this.version = version;
        this.fechaVigencia = fechaVigencia;
        this.fuente = fuente;
        this.rolMinimo = rolMinimo;
    }

    /** Texto indexable para el motor de lenguaje natural. */
    public String textoIndexable() {
        return titulo + ". " + palabrasClave + ". " + pasos.replace('\n', ' ');
    }

    public List<String> listaPasos() {
        return Arrays.stream(pasos.split("\n")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    /** Aplica una nueva version vigente desde hoy (la anterior se guarda en el historial). */
    public void actualizar(String titulo, String pasos, String palabrasClave, String version, LocalDate fechaVigencia) {
        this.titulo = titulo;
        this.pasos = pasos;
        this.palabrasClave = palabrasClave;
        this.version = version;
        this.fechaVigencia = fechaVigencia;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public Area getArea() { return area; }
    public String getCategoria() { return categoria; }
    public String getPasos() { return pasos; }
    public String getPalabrasClave() { return palabrasClave; }
    public String getVersion() { return version; }
    public LocalDate getFechaVigencia() { return fechaVigencia; }
    public String getFuente() { return fuente; }
    public Rol getRolMinimo() { return rolMinimo; }
}

package pe.textil.texassist.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/** Fila de la matriz de responsables (RF03). */
@Entity
@Table(name = "matriz_responsables")
public class Responsable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "area_id", nullable = false)
    private Area area;
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_incidencia", nullable = false, length = 25)
    private TipoIncidencia tipoIncidencia;
    @Column(nullable = false, length = 60)
    private String cargo;
    @Column(nullable = false, length = 80)
    private String nombre;
    @Column(nullable = false, length = 40)
    private String contacto;
    @Column(nullable = false, length = 30)
    private String turno;
    @Column(nullable = false, length = 80)
    private String escalamiento;
    @Column(nullable = false, length = 10)
    private String version;
    @Column(name = "fecha_vigencia", nullable = false)
    private LocalDate fechaVigencia;

    public Long getId() { return id; }
    public Area getArea() { return area; }
    public TipoIncidencia getTipoIncidencia() { return tipoIncidencia; }
    public String getCargo() { return cargo; }
    public String getNombre() { return nombre; }
    public String getContacto() { return contacto; }
    public String getTurno() { return turno; }
    public String getEscalamiento() { return escalamiento; }
    public String getVersion() { return version; }
    public LocalDate getFechaVigencia() { return fechaVigencia; }
}

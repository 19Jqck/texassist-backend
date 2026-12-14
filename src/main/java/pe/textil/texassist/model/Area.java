package pe.textil.texassist.model;

import jakarta.persistence.*;

@Entity
@Table(name = "areas")
public class Area {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 5)
    private String codigo;
    @Column(nullable = false, length = 40)
    private String nombre;
    @Column(nullable = false)
    private Integer orden;

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public Integer getOrden() { return orden; }
}

package pe.textil.texassist.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "vacios_descartados")
public class VacioDescartado {
    @Id
    @Column(name = "consulta_id")
    private Long consultaId;
    @Column(nullable = false, length = 200)
    private String motivo;
    @Column(name = "descartado_por", nullable = false)
    private Long descartadoPor;
    @Column(name = "descartado_en", nullable = false)
    private LocalDateTime descartadoEn;

    public VacioDescartado() {}

    public VacioDescartado(Long consultaId, String motivo, Long descartadoPor, LocalDateTime descartadoEn) {
        this.consultaId = consultaId;
        this.motivo = motivo;
        this.descartadoPor = descartadoPor;
        this.descartadoEn = descartadoEn;
    }

    public Long getConsultaId() { return consultaId; }
}

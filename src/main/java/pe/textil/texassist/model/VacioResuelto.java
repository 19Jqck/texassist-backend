package pe.textil.texassist.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "vacios_resueltos")
public class VacioResuelto {
    @Id
    @Column(name = "consulta_id")
    private Long consultaId;
    @Column(name = "procedimiento_id", nullable = false)
    private Long procedimientoId;
    @Column(name = "resuelto_por", nullable = false)
    private Long resueltoPor;
    @Column(name = "resuelto_en", nullable = false)
    private LocalDateTime resueltoEn;

    public VacioResuelto() {}

    public VacioResuelto(Long consultaId, Long procedimientoId, Long resueltoPor, LocalDateTime resueltoEn) {
        this.consultaId = consultaId;
        this.procedimientoId = procedimientoId;
        this.resueltoPor = resueltoPor;
        this.resueltoEn = resueltoEn;
    }

    public Long getConsultaId() { return consultaId; }
}

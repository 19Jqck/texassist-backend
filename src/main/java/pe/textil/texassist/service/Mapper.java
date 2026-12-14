package pe.textil.texassist.service;

import pe.textil.texassist.dto.AsistenteDtos;
import pe.textil.texassist.dto.AuthDtos;
import pe.textil.texassist.dto.IncidenciaDtos;
import pe.textil.texassist.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Conversion entidad -> DTO. Nunca se exponen entidades JPA en la API. */
public final class Mapper {
    private Mapper() {}

    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static String fecha(LocalDate d) { return d == null ? null : d.format(FECHA); }
    public static String fechaHora(LocalDateTime d) { return d == null ? null : d.format(FECHA_HORA); }

    public static AuthDtos.UsuarioDto usuario(Usuario u) {
        return new AuthDtos.UsuarioDto(u.getId(), u.getUsername(), u.getNombreCompleto(), u.getRol().name(),
                u.getArea() != null ? u.getArea().getCodigo() : null,
                u.getArea() != null ? u.getArea().getNombre() : null);
    }

    public static AsistenteDtos.ProcedimientoDto procedimiento(Procedimiento p) {
        return new AsistenteDtos.ProcedimientoDto(p.getId(), p.getCodigo(), p.getTitulo(),
                p.getArea() != null ? p.getArea().getCodigo() : null,
                p.getArea() != null ? p.getArea().getNombre() : "General",
                p.getCategoria(), p.listaPasos(), p.getVersion(), fecha(p.getFechaVigencia()), p.getFuente(),
                p.getRolMinimo().name(), p.getPalabrasClave());
    }

    public static AsistenteDtos.ResponsableDto responsable(Responsable r) {
        return new AsistenteDtos.ResponsableDto(r.getArea().getNombre(), r.getTipoIncidencia().name(),
                r.getTipoIncidencia().getEtiqueta(), r.getCargo(), r.getNombre(), r.getContacto(), r.getTurno(),
                r.getEscalamiento(), r.getVersion(), fecha(r.getFechaVigencia()));
    }

    public static IncidenciaDtos.IncidenciaDto incidencia(Incidencia i) {
        Responsable r = i.getResponsable();
        return new IncidenciaDtos.IncidenciaDto(i.getId(), i.getCodigo(), i.getArea().getCodigo(),
                i.getArea().getNombre(), i.getTipo().name(), i.getTipo().getEtiqueta(), i.getDescripcion(),
                i.getPedidoCodigo(), i.getReportadoPor().getNombreCompleto(),
                r != null ? r.getCargo() : null, r != null ? r.getNombre() : null, r != null ? r.getContacto() : null,
                i.getEstado().name(), fechaHora(i.getCreadaEn()),
                i.getAtendidaPor() != null ? i.getAtendidaPor().getNombreCompleto() : null,
                fechaHora(i.getAtendidaEn()), i.getObservacion());
    }
}

package pe.textil.texassist.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.textil.texassist.dto.PanelDtos;
import pe.textil.texassist.exception.ApiException;
import pe.textil.texassist.model.Notificacion;
import pe.textil.texassist.model.Rol;
import pe.textil.texassist.repository.NotificacionRepository;
import pe.textil.texassist.repository.UsuarioRepository;
import pe.textil.texassist.security.UsuarioAutenticado;

/** Notificaciones internas: cada usuario solo lee y marca las suyas. */
@Service
public class NotificacionService {

    private final NotificacionRepository notificaciones;
    private final UsuarioRepository usuarios;

    public NotificacionService(NotificacionRepository notificaciones, UsuarioRepository usuarios) {
        this.notificaciones = notificaciones;
        this.usuarios = usuarios;
    }

    public void notificar(Long usuarioId, String tipo, String titulo, String detalle, String enlace) {
        notificaciones.save(new Notificacion(usuarioId, tipo, titulo, detalle, enlace));
    }

    /** Avisa a todos los supervisores activos de un area (excepto a quien genero el evento). */
    public void notificarSupervisores(String areaCodigo, Long excepto, String tipo, String titulo, String detalle, String enlace) {
        usuarios.findByRolAndAreaCodigoAndActivoTrue(Rol.SUPERVISOR, areaCodigo).stream()
                .filter(s -> !s.getId().equals(excepto))
                .forEach(s -> notificar(s.getId(), tipo, titulo, detalle, enlace));
    }

    @Transactional(readOnly = true)
    public PanelDtos.Bandeja bandeja(UsuarioAutenticado u) {
        var lista = notificaciones.findTop30ByUsuarioIdOrderByCreadaEnDesc(u.id()).stream()
                .map(n -> new PanelDtos.NotificacionDto(n.getId(), n.getTipo(), n.getTitulo(), n.getDetalle(),
                        n.getEnlace(), n.isLeida(), Mapper.fechaHora(n.getCreadaEn())))
                .toList();
        return new PanelDtos.Bandeja(notificaciones.countByUsuarioIdAndLeidaFalse(u.id()), lista);
    }

    @Transactional
    public void marcarLeida(Long id, UsuarioAutenticado u) {
        Notificacion n = notificaciones.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("Notificación no encontrada."));
        if (!n.getUsuarioId().equals(u.id())) throw ApiException.prohibido("Esta notificación no es tuya.");
        n.setLeida(true);
    }

    @Transactional
    public void marcarTodas(UsuarioAutenticado u) {
        notificaciones.marcarTodasLeidas(u.id());
    }
}

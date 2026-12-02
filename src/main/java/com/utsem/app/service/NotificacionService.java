package com.utsem.app.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utsem.app.dto.NotificacionResponse;
import com.utsem.app.dto.NotificacionesResponse;
import com.utsem.app.model.Notificacion;
import com.utsem.app.repository.NotificacionRepository;

@Service
public class NotificacionService {

    private final NotificacionRepository repository;

    public NotificacionService(NotificacionRepository repository) {
        this.repository = repository;
    }

    public NotificacionesResponse obtenerNotificaciones() {
        List<NotificacionResponse> notificaciones = repository.findAllByOrderByFechaDesc()
                .stream()
                .filter(n -> !("BLOQUEO_TEMPORAL".equals(n.getTipo())))
                .map(NotificacionResponse::from)
                .toList();
        return new NotificacionesResponse(notificaciones, repository.countByLeidaFalse());
    }

    public List<Notificacion> obtenerNotificacionesDelUsuario(String clvUsuario) {
        List<Notificacion> notificaciones = repository.findByClvUsuarioOrderByFechaDesc(clvUsuario);
        
        // Filtrar notificaciones de BLOQUEO_TEMPORAL si ya no hay bloqueo vigente
        return notificaciones.stream()
                .filter(n -> {
                    if ("BLOQUEO_TEMPORAL".equals(n.getTipo())) {
                        // Esta verificación debería hacerse inyectando BloqueoTemporalService
                        // pero por ahora, podemos simplemente no mostrar BLOQUEO_TEMPORAL histórico
                        // al usuario en la campana - esto se mostrará en un componente separado
                        return false;
                    }
                    return true;
                })
                .toList();
    }

    public long contarNotificacionesNoLeidas(String clvUsuario) {
        List<Notificacion> notificaciones = repository.findByClvUsuarioOrderByFechaDesc(clvUsuario);
        
        // Contar solo notificaciones NO BLOQUEO_TEMPORAL
        return notificaciones.stream()
                .filter(n -> !("BLOQUEO_TEMPORAL".equals(n.getTipo())) && !n.isLeida())
                .count();
    }

    @Transactional
    public void marcarComoLeida(Long id) {
        repository.findById(id).ifPresent(notificacion -> {
            notificacion.setLeida(true);
            repository.save(notificacion);
        });
    }

    @Transactional
    public Notificacion guardarNotificacion(Notificacion notificacion) {
        return repository.save(notificacion);
    }

    @Transactional
    public void crearAlCambiarEstado(String estadoAnterior, String estadoNuevo) {
        if (estadoNuevo == null || estadoNuevo.equals(estadoAnterior)) {
            return;
        }

        String mensaje = mensajeParaEstado(estadoNuevo);
        if (mensaje == null) {
            return;
        }

        Notificacion notificacion = new Notificacion();
        notificacion.setTipo(estadoNuevo);
        notificacion.setMensaje(mensaje);
        notificacion.setFecha(LocalDateTime.now());
        repository.save(notificacion);
    }

    @Transactional
    public void crear(String tipo, String mensaje) {
        Notificacion notificacion = new Notificacion();
        notificacion.setTipo(tipo);
        notificacion.setMensaje(mensaje);
        notificacion.setFecha(LocalDateTime.now());
        repository.save(notificacion);
    }

    private String mensajeParaEstado(String estado) {
        return switch (estado) {
            case "NIVEL_BAJO" -> "El nivel de agua del dispensador está bajo.";
            case "SIN_AGUA" -> "El dispensador se quedó sin agua.";
            case "MANTENIMIENTO" -> "El dispensador requiere mantenimiento.";
            case "FUERA_DE_SERVICIO" -> "El dispensador está fuera de servicio.";
            default -> null;
        };
    }
}

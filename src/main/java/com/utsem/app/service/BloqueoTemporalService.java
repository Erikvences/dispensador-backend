package com.utsem.app.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utsem.app.model.BloqueoTemporal;
import com.utsem.app.model.Notificacion;
import com.utsem.app.repository.BloqueoTemporalRepository;

@Service
public class BloqueoTemporalService {

    @Autowired
    private BloqueoTemporalRepository bloqueoRepository;

    @Autowired
    private NotificacionService notificacionService;

    public static final long DURACION_BLOQUEO_DIAS = 7;
    public static final String ESTADO_VIGENTE = "VIGENTE";
    public static final String ESTADO_EXPIRADO = "EXPIRADO";
    public static final String ESTADO_DESBLOQUEAD = "DESBLOQUEADO";

    /**
     * Crea un nuevo bloqueo temporal para un usuario.
     * El bloqueo dura 7 días desde el momento actual.
     * Si ya existe un bloqueo anterior (vigente, expirado o desbloqueado), lo actualiza.
     * Registra automáticamente una notificación al usuario.
     */
    @Transactional
    public BloqueoTemporal crearBloqueo(String clvUsuario, String clvAdmin, String motivo) {
        
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime fechaFin = ahora.plusDays(DURACION_BLOQUEO_DIAS);

        // Verificar si ya existe un bloqueo anterior (sin importar el estado)
        Optional<BloqueoTemporal> bloqueoExistente = bloqueoRepository.findByClvUsuario(clvUsuario);
        
        if (bloqueoExistente.isPresent()) {
            // Reutilizar el bloqueo anterior y actualizar sus datos
            BloqueoTemporal bloqueo = bloqueoExistente.get();
            bloqueo.setClvAdmin(clvAdmin);
            bloqueo.setFechaInicio(ahora);
            bloqueo.setFechaFin(fechaFin);
            bloqueo.setEstado(ESTADO_VIGENTE);
            bloqueo.setMotivo(motivo != null ? motivo : "Bloqueo temporal por incidencias acumuladas");
            
            BloqueoTemporal bloqueoActualizado = bloqueoRepository.save(bloqueo);
            generarNotificacionBloqueo(clvUsuario, fechaFin);
            return bloqueoActualizado;
        }

        // Si no existe ningún bloqueo anterior, crear uno nuevo
        BloqueoTemporal bloqueo = new BloqueoTemporal();
        bloqueo.setClvBloqueo(generarClaveBloqueo());
        bloqueo.setClvUsuario(clvUsuario);
        bloqueo.setClvAdmin(clvAdmin);
        bloqueo.setFechaInicio(ahora);
        bloqueo.setFechaFin(fechaFin);
        bloqueo.setEstado(ESTADO_VIGENTE);
        bloqueo.setMotivo(motivo != null ? motivo : "Bloqueo temporal por incidencias acumuladas");
        bloqueo.setFechaCreacion(ahora);

        BloqueoTemporal bloqueoGuardado = bloqueoRepository.save(bloqueo);

        generarNotificacionBloqueo(clvUsuario, fechaFin);

        return bloqueoGuardado;
    }

    /**
     * Obtiene el bloqueo vigente para un usuario, si existe.
     * Verifica automáticamente si ya expiró.
     */
    public Optional<BloqueoTemporal> obtenerBloqueoVigente(String clvUsuario) {
        Optional<BloqueoTemporal> bloqueo = bloqueoRepository.findByClvUsuario(clvUsuario);
        
        if (bloqueo.isPresent()) {
            BloqueoTemporal b = bloqueo.get();
            
            if (ESTADO_VIGENTE.equals(b.getEstado()) && LocalDateTime.now().isBefore(b.getFechaFin())) {
                return Optional.of(b);
            } else if (ESTADO_VIGENTE.equals(b.getEstado()) && LocalDateTime.now().isAfter(b.getFechaFin())) {
                b.setEstado(ESTADO_EXPIRADO);
                bloqueoRepository.save(b);
            }
        }
        
        return Optional.empty();
    }

    /**
     * Verifica si un usuario está bloqueado actualmente.
     */
    public boolean estaUsuarioBloqueado(String clvUsuario) {
        return obtenerBloqueoVigente(clvUsuario).isPresent();
    }

    /**
     * Desbloquea un usuario de forma manual.
     * NOTA: Ahora esta operación está deshabilitada. Los usuarios solo se desbloquean
     * automáticamente cuando expira el período de 7 días.
     */
    @Transactional
    public BloqueoTemporal desbloquearUsuario(String clvUsuario) {
        // La funcionalidad de desbloqueo manual ha sido deshabilitada.
        // Los usuarios se desbloquean automáticamente al expirar los 7 días.
        return null;
    }

    /**
     * Obtiene el historial de bloqueos de un usuario.
     */
    public List<BloqueoTemporal> consultarHistorialBloqueos(String clvUsuario) {
        return bloqueoRepository.findByClvUsuarioOrderByFechaCreacionDesc(clvUsuario);
    }

    /**
     * Obtiene la información del bloqueo vigente con fecha de finalización.
     * Útil para devolver al cliente información sobre cuándo termina el bloqueo.
     */
    public BloqueoTemporalDTO obtenerInfoBloqueo(String clvUsuario) {
        Optional<BloqueoTemporal> bloqueo = obtenerBloqueoVigente(clvUsuario);
        
        if (bloqueo.isPresent()) {
            BloqueoTemporal b = bloqueo.get();
            return new BloqueoTemporalDTO(
                b.getClvBloqueo(),
                b.getFechaFin(),
                b.getMotivo()
            );
        }
        
        return null;
    }

    /**
     * Genera una clave única para el bloqueo.
     */
    private String generarClaveBloqueo() {
        String clave;
        do {
            clave = "BLQ" + UUID.randomUUID().toString().substring(0, 7).toUpperCase();
        } while (bloqueoRepository.existsById(clave));
        return clave;
    }

    /**
     * Genera una notificación para informar al usuario sobre su bloqueo.
     */
    private void generarNotificacionBloqueo(String clvUsuario, LocalDateTime fechaFin) {
        String mensaje = String.format(
            "Tu cuenta ha sido bloqueada. El bloqueo vencerá el %s. " +
            "Por favor, contacta al administrador si tienes preguntas.",
            fechaFin
        );

        Notificacion notif = new Notificacion();
        notif.setClvUsuario(clvUsuario);
        notif.setTipo("BLOQUEO_TEMPORAL");
        notif.setMensaje(mensaje);
        notif.setLeida(false);
        notif.setFecha(LocalDateTime.now());

        notificacionService.guardarNotificacion(notif);
    }

    /**
     * DTO simple para devolver información del bloqueo.
     */
    public static class BloqueoTemporalDTO {
        public String clvBloqueo;
        public LocalDateTime fechaFin;
        public String motivo;

        public BloqueoTemporalDTO(String clvBloqueo, LocalDateTime fechaFin, String motivo) {
            this.clvBloqueo = clvBloqueo;
            this.fechaFin = fechaFin;
            this.motivo = motivo;
        }

        public String getClvBloqueo() { return clvBloqueo; }
        public LocalDateTime getFechaFin() { return fechaFin; }
        public String getMotivo() { return motivo; }
    }
}

package com.utsem.app.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utsem.app.model.Incidencia;
import com.utsem.app.model.Notificacion;
import com.utsem.app.model.Usuario;
import com.utsem.app.repository.IncidenciaRepository;
import com.utsem.app.repository.UsuarioRepository;

@Service
public class IncidenciaService {

    @Autowired
    private IncidenciaRepository incidenciaRepository;

    @Autowired
    private NotificacionService notificacionService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public static final String TIPO_RETIRO_REPETIDO = "RETIRO_REPETIDO_BOTELLA";
    public static final int LIMITE_INCIDENCIAS = 3;

    /**
     * Registra una nueva incidencia para un usuario.
     * Evita duplicados: si ya existe una incidencia del mismo tipo
     * para la misma sesión QR, no se registra de nuevo.
     * Envía notificaciones al usuario y al admin.
     */
    @Transactional
    public Incidencia registrarIncidencia(String clvUsuario, String clvSesionQr, 
                                         String tipoIncidencia, String descripcion) {
        
        if (clvSesionQr != null && tipoIncidencia != null) {
            if (incidenciaRepository.findByClvSesionQrAndTipoIncidencia(clvSesionQr, tipoIncidencia).isPresent()) {
                return null;
            }
        }

        Incidencia incidencia = new Incidencia();
        incidencia.setClvIncidencia(generarClaveIncidencia());
        incidencia.setClvUsuario(clvUsuario);
        incidencia.setClvSesionQr(clvSesionQr);
        incidencia.setTipoIncidencia(tipoIncidencia);
        incidencia.setDescripcion(descripcion);
        incidencia.setFechaRegistro(LocalDateTime.now());
        incidencia.setEstado("REGISTRADA");

        Incidencia incidenciaGuardada = incidenciaRepository.save(incidencia);

        long totalIncidencias = contarIncidenciasUsuario(clvUsuario);
        Usuario usuario = usuarioRepository.findById(clvUsuario).orElse(null);

        enviarNotificacionesIncidencia(clvUsuario, usuario, totalIncidencias);

        return incidenciaGuardada;
    }

    public boolean existeIncidencia(String clvSesionQr, String tipoIncidencia) {
        return incidenciaRepository.findByClvSesionQrAndTipoIncidencia(clvSesionQr, tipoIncidencia).isPresent();
    }

    /**
     * Consulta todas las incidencias de un usuario.
     */
    public List<Incidencia> consultarIncidenciasUsuario(String clvUsuario) {
        return incidenciaRepository.findByClvUsuarioOrderByFechaRegistroDesc(clvUsuario);
    }

    /**
     * Cuenta el número total de incidencias registradas para un usuario.
     */
    public long contarIncidenciasUsuario(String clvUsuario) {
        return incidenciaRepository.countByClvUsuario(clvUsuario);
    }

    /**
     * Cuenta solo las incidencias activas de un usuario.
     * Las incidencias se consideran "activas" solo si se registraron dentro de los últimos 7 días
     * desde la fecha del bloqueo (o desde hoy si no hay bloqueo).
     * Esto asegura que después de 7 días, las incidencias que causaron el bloqueo
     * ya no afecten al usuario.
     */
    public long contarIncidenciasActivasUsuario(String clvUsuario, BloqueoTemporalService bloqueoService) {
        List<Incidencia> todasIncidencias = incidenciaRepository.findByClvUsuarioOrderByFechaRegistroDesc(clvUsuario);
        
        // Obtener la fecha límite: hace 7 días desde el inicio del bloqueo (o desde hoy)
        LocalDateTime fechaLimite = LocalDateTime.now().minusDays(BloqueoTemporalService.DURACION_BLOQUEO_DIAS);
        
        // Contar solo las incidencias que se registraron después de la fecha límite
        return todasIncidencias.stream()
            .filter(inc -> inc.getFechaRegistro().isAfter(fechaLimite))
            .count();
    }

    /**
     * Verifica si un usuario ha alcanzado el límite de incidencias (3).
     */
    public boolean alcanzaLimiteIncidencias(String clvUsuario) {
        return contarIncidenciasUsuario(clvUsuario) >= LIMITE_INCIDENCIAS;
    }

    /**
     * Verifica si un usuario ha alcanzado el límite de incidencias activas (dentro de 7 días).
     * Este método es usado para bloqueos automáticos después de expiración.
     */
    public boolean alcanzaLimiteIncidenciasActivas(String clvUsuario, BloqueoTemporalService bloqueoService) {
        return contarIncidenciasActivasUsuario(clvUsuario, bloqueoService) >= LIMITE_INCIDENCIAS;
    }

    /**
     * Envía notificaciones al usuario y a los administradores cuando se registra una incidencia
     */
    private void enviarNotificacionesIncidencia(String clvUsuario, Usuario usuario, long totalIncidencias) {
        // Notificación al usuario
        String mensajeUsuario = String.format(
            "Se ha registrado una incidencia en tu cuenta. Tienes %d de %d incidencias. " +
            "Si alcanzas %d incidencias, el administrador podría bloquear tu cuenta por uso indebido.",
            totalIncidencias, LIMITE_INCIDENCIAS, LIMITE_INCIDENCIAS
        );

        Notificacion notifUsuario = new Notificacion();
        notifUsuario.setClvUsuario(clvUsuario);
        notifUsuario.setTipo("INCIDENCIA_REGISTRADA");
        notifUsuario.setMensaje(mensajeUsuario);
        notifUsuario.setLeida(false);
        notifUsuario.setFecha(LocalDateTime.now());
        notificacionService.guardarNotificacion(notifUsuario);

        // Notificación a los administradores
        String nombreUsuario = usuario != null ? usuario.getNombreusu() : clvUsuario;
        String mensajeAdmin = String.format(
            "El usuario %s (%s) ha cometido una incidencia. Total de incidencias: %d/%d",
            nombreUsuario, clvUsuario, totalIncidencias, LIMITE_INCIDENCIAS
        );

        Notificacion notifAdmin = new Notificacion();
        notifAdmin.setTipo("INCIDENCIA_USUARIO");
        notifAdmin.setMensaje(mensajeAdmin);
        notifAdmin.setLeida(false);
        notifAdmin.setFecha(LocalDateTime.now());
        // Sin clvUsuario, esto la hace visible para todos los admins
        notificacionService.guardarNotificacion(notifAdmin);
    }

    private String generarClaveIncidencia() {
        String clave;
        do {
            clave = "INC" + UUID.randomUUID().toString().substring(0, 7).toUpperCase();
        } while (incidenciaRepository.existsById(clave));
        return clave;
    }
}

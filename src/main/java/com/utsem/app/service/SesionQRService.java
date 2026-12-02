package com.utsem.app.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utsem.app.dto.FinalizarSesionRequest;
import com.utsem.app.dto.FinalizarSesionResponse;
import com.utsem.app.dto.GenerarSesionRequest;
import com.utsem.app.dto.SesionResponse;
import com.utsem.app.dto.ValidarQRResponse;
import com.utsem.app.model.Dispensador;
import com.utsem.app.model.RegistroConsumo;
import com.utsem.app.model.SesionQR;
import com.utsem.app.model.Usuario;
import com.utsem.app.repository.DispensadorRepository;
import com.utsem.app.repository.RegistroConsumoRepository;
import com.utsem.app.repository.SesionQRRepository;
import com.utsem.app.repository.UsuarioRepository;
import com.utsem.app.util.GeneradorClaves;

@Service
public class SesionQRService {

    private static final String DISPENSADOR_DEFAULT = "DIS001";
        private static final Set<String> ESTADOS_NO_OPERABLES = Set.of(
            "MANTENIMIENTO", "SIN_AGUA", "DESCONECTADO", "FUERA_DE_SERVICIO");
    private static final Set<String> ESTADOS_FALLO = Set.of(
            "ERROR", "INTERRUMPIDA", "FALLIDA", "CANCELADA");
    private static final double MAX_LITROS_SENSOR = 20.0;

    private final SesionQRRepository repository;
    private final DispensadorRepository dispensadorRepository;
    private final RegistroConsumoRepository registroConsumoRepository;
    private final UsuarioRepository usuarioRepository;
        private final NotificacionService notificacionService;
    private final IncidenciaService incidenciaService;
    private final BloqueoTemporalService bloqueoTemporalService;
    private final EsperaVisitanteService esperaVisitanteService;

    public SesionQRService(SesionQRRepository repository, DispensadorRepository dispensadorRepository,
            RegistroConsumoRepository registroConsumoRepository, UsuarioRepository usuarioRepository,
            NotificacionService notificacionService, IncidenciaService incidenciaService,
            BloqueoTemporalService bloqueoTemporalService, EsperaVisitanteService esperaVisitanteService) {
        this.esperaVisitanteService = esperaVisitanteService;
        this.repository = repository;
        this.dispensadorRepository = dispensadorRepository;
        this.registroConsumoRepository = registroConsumoRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacionService = notificacionService;
        this.incidenciaService = incidenciaService;
        this.bloqueoTemporalService = bloqueoTemporalService;
    }

    @Transactional
    public SesionResponse generarSesion(GenerarSesionRequest request) {
        if (request == null || esTextoVacio(request.getClvUsuario())) {
            return sesionError("Usuario requerido.");
        }

        if (!usuarioRepository.existsById(request.getClvUsuario())) {
            return sesionError("El usuario no existe.");
        }

        Optional<Usuario> usuarioOpt = usuarioRepository.findById(request.getClvUsuario());
        if (usuarioOpt.isEmpty() || !"ACTIVO".equalsIgnoreCase(usuarioOpt.get().getEstadousu())) {
            return sesionError("El usuario no está activo.");
        }
        
        // R5: Verificar si el usuario está bloqueado temporalmente
        if (bloqueoTemporalService != null && bloqueoTemporalService.estaUsuarioBloqueado(request.getClvUsuario())) {
            return sesionError("Tu cuenta está bloqueada. No puedes generar códigos QR en este momento.");
        }
        
        Usuario usuarioGenera = usuarioOpt.get();
        if ("ROL003".equals(usuarioGenera.getClvRol()) && !usuarioGenera.isCorreoVerificado()) {
            return sesionError("Debes verificar tu correo electrónico antes de generar un código QR.");
        }

        Optional<LocalDateTime> finEspera = "ROL003".equals(usuarioGenera.getClvRol())
                ? esperaVisitanteService.fechaFinEspera(request.getClvUsuario())
                : Optional.empty();
        if (finEspera.isPresent()) {
            return sesionError(
                    "Completaste una dispensación recientemente. Podrás generar otro código QR a partir del "
                    + EsperaVisitanteService.formatear(finEspera.get()) + ".");
        }

        if (!esLitroValido(request.getLitros()) || !List.of(1.0, 1.5).contains(redondearLitros(request.getLitros()))) {
            return sesionError("Solo se permiten 1 litro o 1.5 litros.");
        }

        Optional<SesionQR> existente = repository.findByClvUsuarioAndEstadoInForUpdate(
            request.getClvUsuario(), List.of("ACTIVA", "EN_PROCESO", "EN_PAUSA"));

        if (existente.isPresent()) {
            SesionQR sesion = existente.get();

            if ("ACTIVA".equals(sesion.getEstado()) && sesion.getFechaExpiracion().isBefore(LocalDateTime.now())) {
                sesion.setEstado("EXPIRADA");
                repository.save(sesion);
            } else {
                return sesionError("Ya existe un código QR activo o en proceso.");
            }
        }

        Optional<SesionQR> ultimaUtilizadaReciente = repository.findFirstByClvUsuarioAndEstadoAndFechaCreacionAfterOrderByFechaCreacionDesc(
                request.getClvUsuario(), "UTILIZADA", LocalDateTime.now().minusHours(3));

        if (ultimaUtilizadaReciente.isPresent()) {
            return sesionError("No puede generar otro código QR hasta que hayan pasado 3 horas desde el último uso.");
        }

        Optional<Dispensador> dispensadorOpt = dispensadorRepository.findByIdForUpdate(DISPENSADOR_DEFAULT);
        if (dispensadorOpt.isEmpty()) {
            return sesionError("Dispensador no encontrado.");
        }

        Dispensador dispensador = dispensadorOpt.get();
            // Threshold logic: SIN_AGUA if <= 4L (non-operable), NIVEL_BAJO if <= 6L (warning)
            double volumen = dispensador.getVolumenActual() == null ? 0.0 : dispensador.getVolumenActual();
            boolean avisoNivelBajo = false;
            if (volumen <= 4.0) {
                dispensador.setEstado("SIN_AGUA");
                dispensador.setFechaActualizacion(LocalDateTime.now());
                dispensadorRepository.save(dispensador);
                return sesionError("El dispensador no tiene suficiente agua (estado SIN_AGUA).");
            } else if (volumen <= 6.0) {
                dispensador.setEstado("NIVEL_BAJO");
                dispensador.setFechaActualizacion(LocalDateTime.now());
                dispensadorRepository.save(dispensador);
                avisoNivelBajo = true;
            }
        String validacionTanque = validarDispensadorParaOperacion(dispensador, request.getLitros());
        if (validacionTanque != null) {
            return sesionError(validacionTanque);
        }

        SesionQR nueva = new SesionQR();
        nueva.setClvSesion(UUID.randomUUID().toString().substring(0, 10));
        nueva.setTokenQR(GeneradorClaves.generarTokenQR());
        nueva.setLitros(redondearLitros(request.getLitros()));
        nueva.setFechaCreacion(Instant.now());
        nueva.setFechaExpiracion(Instant.now().plusSeconds(120));
        nueva.setEstado("ACTIVA");
        nueva.setClvUsuario(request.getClvUsuario());
        nueva.setClvDispensador(DISPENSADOR_DEFAULT);

        repository.save(nueva);

        SesionResponse response = sesionOk("Código QR generado correctamente.");
        llenarSesionResponse(response, nueva);
        if (avisoNivelBajo) {
            response.setMensaje(response.getMensaje() + " Advertencia: el nivel del tanque es bajo (NIVEL_BAJO). Es posible que no se llene completamente.");
        }
        return response;
    }

    public SesionResponse obtenerSesionActiva(String clvUsuario) {
        Optional<SesionQR> sesion = repository.findByClvUsuarioAndEstadoIn(
            clvUsuario, List.of("ACTIVA", "EN_PROCESO", "EN_PAUSA"));

        if (sesion.isEmpty()) {
            return null;
        }

        SesionQR actual = sesion.get();

        if ("ACTIVA".equals(actual.getEstado()) && actual.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            actual.setEstado("EXPIRADA");
            repository.save(actual);
            return null;
        }

        SesionResponse response = sesionOk("Sesión activa encontrada.");
        llenarSesionResponse(response, actual);
        return response;
    }

    @Transactional(readOnly = true)
    public SesionResponse obtenerEstadoSesion(String tokenQR) {
        if (esTextoVacio(tokenQR)) {
            return sesionError("Token QR requerido.");
        }
        Optional<SesionQR> sesion = repository.findByTokenQR(tokenQR);
        if (sesion.isEmpty()) {
            return sesionError("No se encontró la sesión del código QR.");
        }
        SesionQR actual = sesion.get();
        SesionResponse response = sesionOk("Estado de sesión encontrado.");
        response.setEstado(actual.getEstado());
        if ("CANCELADA".equals(actual.getEstado())
                && incidenciaService.existeIncidencia(actual.getClvSesion(), IncidenciaService.TIPO_RETIRO_REPETIDO)) {
            response.setMotivo(IncidenciaService.TIPO_RETIRO_REPETIDO);
        }
        return response;
    }

    @Transactional
    public ValidarQRResponse validarQR(String tokenQR) {
        ValidarQRResponse response = new ValidarQRResponse();

        if (esTextoVacio(tokenQR)) {
            response.setSuccess(false);
            response.setMensaje("Token QR requerido.");
            return response;
        }

        Optional<SesionQR> sesion = repository.findByTokenQRForUpdate(tokenQR);

        if (sesion.isEmpty()) {
            response.setSuccess(false);
            response.setMensaje("No se encontró el código QR.");
            return response;
        }

        SesionQR actual = sesion.get();

        if (!usuarioRepository.existsById(actual.getClvUsuario())) {
            response.setSuccess(false);
            response.setMensaje("El usuario asociado al código QR no existe.");
            return response;
        }
        
        if (visitanteYaRealizoLlenado(actual.getClvUsuario())) {
            response.setSuccess(false);
            response.setMensaje(
                    "Este visitante completó una dispensación en las últimas 24 horas."
            );
            return response;
        }

        Optional<Dispensador> dispensadorOpt = dispensadorRepository.findByIdForUpdate(actual.getClvDispensador());
        if (dispensadorOpt.isEmpty()) {
            response.setSuccess(false);
            response.setMensaje("El dispensador asociado al QR no existe.");
            return response;
        }

        if ("EN_PROCESO".equals(actual.getEstado())) {
            response.setSuccess(false);
            response.setMensaje("Esta sesión ya está en proceso.");
            response.setEstado(actual.getEstado());
            return response;
        }

        if ("UTILIZADA".equals(actual.getEstado())) {
            response.setSuccess(false);
            response.setMensaje("Este código QR ya fue utilizado.");
            response.setEstado(actual.getEstado());
            return response;
        }

        if (!"ACTIVA".equals(actual.getEstado())) {
            response.setSuccess(false);
            response.setMensaje("La sesión no está activa.");
            response.setEstado(actual.getEstado());
            return response;
        }

        if (actual.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            actual.setEstado("EXPIRADA");
            repository.save(actual);
            response.setSuccess(false);
            response.setMensaje("El QR ha expirado.");
            response.setEstado(actual.getEstado());
            return response;
        }

        Dispensador dispensador = dispensadorOpt.get();
        String validacionTanque = validarDispensadorParaOperacion(dispensador, actual.getLitros());
        if (validacionTanque != null) {
            response.setSuccess(false);
            response.setMensaje(validacionTanque);
            return response;
        }

        actual.setEstado("EN_PROCESO");
        repository.save(actual);

        response.setSuccess(true);
            response.setMensaje("Código QR válido. Coloque su botella.");
        response.setTokenQR(actual.getTokenQR());
        response.setLitros(actual.getLitros());
        response.setEstado(actual.getEstado());
        response.setFechaExpiracion(actual.getFechaExpiracion());

        return response;
    }

    @Transactional
    public FinalizarSesionResponse finalizarSesion(FinalizarSesionRequest request) {
        FinalizarSesionResponse response = new FinalizarSesionResponse();

        if (request == null || esTextoVacio(request.getTokenQR())) {
            response.setSuccess(false);
            response.setMensaje("Token QR requerido.");
            return response;
        }

        String estadoProceso = normalizarEstadoProceso(request.getEstadoProceso());
        if (!datosFinalizacionValidos(request, estadoProceso)) {
            response.setSuccess(false);
            response.setMensaje("Los datos de dispensación no son válidos.");
            return response;
        }

        Optional<SesionQR> sesion = repository.findByTokenQRForUpdate(request.getTokenQR());

        if (sesion.isEmpty()) {
            response.setSuccess(false);
            response.setMensaje("No se encontró la sesión del código QR.");
            return response;
        }

        SesionQR actual = sesion.get();

        Optional<RegistroConsumo> registroExistente = registroConsumoRepository.findByClvSesion(actual.getClvSesion());
        if (registroExistente.isPresent()) {
            response.setSuccess(false);
            response.setMensaje("El consumo ya está registrado.");
            response.setEstadoSesion(actual.getEstado());
            response.setClvRegistro(registroExistente.get().getClvRegistro());
            return response;
        }

        if (ESTADOS_FALLO.contains(estadoProceso)) {
            if ("CANCELADA".equals(estadoProceso)) {
                boolean retiroRepetido = IncidenciaService.TIPO_RETIRO_REPETIDO.equals(request.getMotivo());
                if ("CANCELADA".equals(actual.getEstado())) {
                    boolean incidenciaRegistrada = incidenciaService.existeIncidencia(
                            actual.getClvSesion(), IncidenciaService.TIPO_RETIRO_REPETIDO);
                    response.setSuccess(retiroRepetido == incidenciaRegistrada);
                    response.setMensaje(retiroRepetido == incidenciaRegistrada
                            ? "Dispensación cancelada."
                            : "La sesión ya fue cancelada con otro motivo.");
                    response.setEstadoSesion(actual.getEstado());
                    return response;
                }
                if (!List.of("ACTIVA", "EN_PROCESO", "EN_PAUSA").contains(actual.getEstado())) {
                    response.setSuccess(false);
                    response.setMensaje("La sesión no puede cancelarse en su estado actual.");
                    response.setEstadoSesion(actual.getEstado());
                    return response;
                }
                if (retiroRepetido && !"EN_PROCESO".equals(actual.getEstado())) {
                    response.setSuccess(false);
                    response.setMensaje("La incidencia requiere una sesión en proceso.");
                    response.setEstadoSesion(actual.getEstado());
                    return response;
                }
            }
            actual.setEstado(estadoProceso);
            repository.save(actual);
            
            // R5: Registrar incidencia si el motivo es RETIRO_REPETIDO_BOTELLA
            if ("CANCELADA".equals(estadoProceso) && 
                "RETIRO_REPETIDO_BOTELLA".equals(request.getMotivo())) {
                incidenciaService.registrarIncidencia(
                    actual.getClvUsuario(),
                    actual.getClvSesion(),
                    IncidenciaService.TIPO_RETIRO_REPETIDO,
                    "Cancelación por retiro repetido de botella durante dispensación"
                );
            }
            
            notificacionService.crear("SESION_" + estadoProceso,
                    "Una sesión de dispensado terminó con estado " + estadoProceso + ".");
            response.setSuccess(true);
            response.setMensaje("Dispensación cancelada.");
            response.setEstadoSesion(actual.getEstado());
            return response;
        }

        if (!"EN_PROCESO".equals(actual.getEstado())) {
            response.setSuccess(false);
            response.setMensaje("La sesión no está en proceso.");
            response.setEstadoSesion(actual.getEstado());
            return response;
        }
        
     // Verificar la autorización de visitantes antes de completar el consumo.
        if ("COMPLETADA".equals(estadoProceso)) {

            Optional<Usuario> usuarioBloqueado =
                    usuarioRepository.findByClvUsuarioForUpdate(actual.getClvUsuario());

            if (usuarioBloqueado.isEmpty()) {
                response.setSuccess(false);
                response.setMensaje("El usuario asociado no existe.");
                return response;
            }

            Usuario usuario = usuarioBloqueado.get();

            if ("ROL003".equals(usuario.getClvRol())
                    && esperaVisitanteService.fechaFinEspera(actual.getClvUsuario()).isPresent()) {
                response.setSuccess(false);
                response.setMensaje(
                        "El visitante completó una dispensación en las últimas 24 horas."
                );
                response.setEstadoSesion(actual.getEstado());
                return response;
            }
        }

        Optional<Dispensador> dispensadorOpt = dispensadorRepository.findByIdForUpdate(actual.getClvDispensador());

        if (dispensadorOpt.isEmpty()) {
            response.setSuccess(false);
            response.setMensaje("Dispensador no encontrado.");
            return response;
        }

        Dispensador dispensador = dispensadorOpt.get();
        if (!volumenTanqueValido(dispensador)) {
            response.setSuccess(false);
            response.setMensaje("El volumen del tanque no es válido.");
            return response;
        }

        if (request.getLitrosReales() < 0 || request.getTiempoDispensacion() < 0 || request.getPulsosSensor() < 0) {
            response.setSuccess(false);
            response.setMensaje("Los valores del sensor no pueden ser negativos.");
            return response;
        }

        if (dispensador.getVolumenActual() < request.getLitrosReales()) {
            response.setSuccess(false);
            response.setMensaje("Agua insuficiente en el tanque.");
            return response;
        }

        double nuevoVolumen = dispensador.getVolumenActual() - request.getLitrosReales();

        RegistroConsumo registro = new RegistroConsumo();
        registro.setClvRegistro(UUID.randomUUID().toString().substring(0, 10));
        registro.setClvUsuario(actual.getClvUsuario());
        registro.setClvDispensador(actual.getClvDispensador());
        registro.setClvSesion(actual.getClvSesion());
        registro.setLitrosSolicitados(actual.getLitros());
        registro.setLitrosReales(request.getLitrosReales());
        registro.setTiempoDispensacion(request.getTiempoDispensacion());
        registro.setPulsosSensor(request.getPulsosSensor());
        // Un único instante (truncado a segundos, precisión de la columna TIME) evita que fecha y
        // hora queden en días distintos si la llamada cruza la medianoche.
        LocalDateTime completada = LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        registro.setFecha(completada.toLocalDate());
        registro.setHora(completada.toLocalTime());
        registro.setEstado(estadoProceso);

        registroConsumoRepository.save(registro);

        dispensador.setVolumenActual(nuevoVolumen);
        if (nuevoVolumen == 0) {
            dispensador.setEstado("SIN_AGUA");
        }
        dispensador.setFechaActualizacion(LocalDateTime.now());
        dispensadorRepository.save(dispensador);

        actual.setEstado("UTILIZADA");
        repository.save(actual);

        response.setSuccess(true);
        response.setMensaje("Dispensación finalizada correctamente.");
        response.setEstadoSesion(actual.getEstado());
        response.setClvRegistro(registro.getClvRegistro());
        response.setVolumenActual(dispensador.getVolumenActual());

        return response;
    }

    @Transactional
    public SesionResponse pausarSesion(String tokenQR) {
        SesionResponse response = new SesionResponse();

        if (esTextoVacio(tokenQR)) {
            response.setSuccess(false);
            response.setMensaje("Token QR requerido.");
            return response;
        }

        Optional<SesionQR> sesion = repository.findByTokenQRForUpdate(tokenQR);

        if (sesion.isEmpty()) {
            response.setSuccess(false);
            response.setMensaje("No se encontró la sesión del código QR.");
            return response;
        }

        SesionQR actual = sesion.get();

        if (!"EN_PROCESO".equals(actual.getEstado())) {
            response.setSuccess(false);
            response.setMensaje("Solo se pueden pausar sesiones en proceso.");
            return response;
        }

        actual.setEstado("EN_PAUSA");
        repository.save(actual);

        response.setSuccess(true);
        response.setMensaje("Sesión pausada.");
        response.setEstado(actual.getEstado());
        return response;
    }

    @Transactional
    public SesionResponse reanudarSesion(String tokenQR) {
        SesionResponse response = new SesionResponse();

        if (esTextoVacio(tokenQR)) {
            response.setSuccess(false);
            response.setMensaje("Token QR requerido.");
            return response;
        }

        Optional<SesionQR> sesion = repository.findByTokenQRForUpdate(tokenQR);

        if (sesion.isEmpty()) {
            response.setSuccess(false);
            response.setMensaje("No se encontró la sesión del código QR.");
            return response;
        }

        SesionQR actual = sesion.get();

        if (!"EN_PAUSA".equals(actual.getEstado())) {
            response.setSuccess(false);
            response.setMensaje("Solo se pueden reanudar sesiones pausadas.");
            return response;
        }

        actual.setEstado("EN_PROCESO");
        repository.save(actual);

        response.setSuccess(true);
        response.setMensaje("Sesión reanudada.");
        response.setEstado(actual.getEstado());
        return response;
    }

    private boolean datosFinalizacionValidos(FinalizarSesionRequest request, String estadoProceso) {
        boolean litrosValidos = "CANCELADA".equals(estadoProceso)
                ? request.getLitrosReales() != null && Double.isFinite(request.getLitrosReales())
                    && request.getLitrosReales() >= 0
                : esLitroValido(request.getLitrosReales());
        return litrosValidos
                && request.getLitrosReales() <= MAX_LITROS_SENSOR
                && request.getTiempoDispensacion() != null
                && request.getTiempoDispensacion() >= 0
                && request.getPulsosSensor() != null
                && request.getPulsosSensor() >= 0;
    }

    private double redondearLitros(Double litros) {
        return Math.round(litros * 10.0) / 10.0;
    }

    private String validarDispensadorParaOperacion(Dispensador dispensador, Double litrosSolicitados) {
        if (ESTADOS_NO_OPERABLES.contains(dispensador.getEstado())) {
            return "El dispensador no esta disponible.";
        }

        if (!volumenTanqueValido(dispensador)) {
            return "Volumen del tanque invalido.";
        }

        if (dispensador.getVolumenActual() < litrosSolicitados) {
            if (dispensador.getVolumenActual() == 0) {
                dispensador.setEstado("SIN_AGUA");
                dispensador.setFechaActualizacion(LocalDateTime.now());
                dispensadorRepository.save(dispensador);
            }
            return "Agua insuficiente en el tanque.";
        }

        return null;
    }

    private boolean volumenTanqueValido(Dispensador dispensador) {
        return dispensador.getCapacidadLitros() != null
                && dispensador.getVolumenActual() != null
                && Double.isFinite(dispensador.getCapacidadLitros())
                && Double.isFinite(dispensador.getVolumenActual())
                && dispensador.getCapacidadLitros() > 0
                && dispensador.getVolumenActual() >= 0
                && dispensador.getVolumenActual() <= dispensador.getCapacidadLitros();
    }

    private boolean esLitroValido(Double litros) {
        return litros != null && Double.isFinite(litros) && litros > 0;
    }

    private boolean esTextoVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private String normalizarEstadoProceso(String estadoProceso) {
        if (estadoProceso == null || estadoProceso.isBlank()) {
            return "COMPLETADA";
        }
        return estadoProceso.trim().toUpperCase();
    }

    private SesionResponse sesionError(String mensaje) {
        SesionResponse response = new SesionResponse();
        response.setSuccess(false);
        response.setMensaje(mensaje);
        return response;
    }

    private SesionResponse sesionOk(String mensaje) {
        SesionResponse response = new SesionResponse();
        response.setSuccess(true);
        response.setMensaje(mensaje);
        return response;
    }

    private void llenarSesionResponse(SesionResponse response, SesionQR sesion) {
        response.setTokenQR(sesion.getTokenQR());
        response.setLitros(sesion.getLitros());
        response.setFechaExpiracion(sesion.getFechaExpiracion());
        response.setEstado(sesion.getEstado());
    }
    
    public boolean visitanteYaRealizoLlenado(String clvUsuario) {

        Optional<Usuario> usuarioOpt = usuarioRepository.findById(clvUsuario);

        if (usuarioOpt.isEmpty()) {
            return false;
        }

        Usuario usuario = usuarioOpt.get();

        return "ROL003".equals(usuario.getClvRol())
                && esperaVisitanteService.fechaFinEspera(clvUsuario).isPresent();
    }
}

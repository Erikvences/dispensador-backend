package com.utsem.app.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utsem.app.dto.RegistroUsuarioResponse;
import com.utsem.app.model.Usuario;
import com.utsem.app.model.VerificacionCorreo;
import com.utsem.app.repository.UsuarioRepository;
import com.utsem.app.repository.VerificacionCorreoRepository;

/**
 * Verificación de correo de visitantes.
 *
 * Registro nuevo: los datos quedan en verificacion_correo (sin crear usuario) y la cuenta se
 * crea solo cuando se confirma el código enviado al correo. Así nadie puede ocupar un correo
 * ajeno: el último registro reemplaza al anterior y solo quien lee el correo puede confirmarlo.
 * Visitantes existentes sin verificar: se verifican con el mismo código sin cambiar sus datos
 * hasta que el dueño del correo se registre de nuevo y confirme.
 */
@Service
public class VerificacionCorreoService {

    public static final int VIGENCIA_MINUTOS = 10;
    private static final int MAX_INTENTOS = 5;
    private static final int SEGUNDOS_ENTRE_ENVIOS = 60;
    private static final int MAX_ENVIOS_POR_HORA = 5;
    private static final int HORAS_RETENCION = 24;

    public static final String MENSAJE_SOLICITUD =
            "Si el correo puede registrarse o verificarse, enviamos un código. "
            + "Vence en " + VIGENCIA_MINUTOS + " minutos.";
    private static final String MENSAJE_CODIGO_INVALIDO =
            "Código incorrecto o vencido. Solicita un nuevo código si es necesario.";

    private final SecureRandom random = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final VerificacionCorreoRepository repository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final CorreoService correoService;

    public VerificacionCorreoService(UsuarioRepository usuarioRepository,
            VerificacionCorreoRepository repository,
            BCryptPasswordEncoder passwordEncoder,
            CorreoService correoService) {
        this.usuarioRepository = usuarioRepository;
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.correoService = correoService;
    }

    /** Registro de visitante - Direct creation without email verification */
    @Transactional
    public RegistroUsuarioResponse registrarPendiente(String nombre, String apePat, String apeMat,
            String correoCrudo, String passwordHash) {

        String correo = normalizar(correoCrudo);

        Optional<Usuario> existente = usuarioRepository.findByCorreo(correo);
        if (existente.isPresent()) {
            return new RegistroUsuarioResponse(false, "El correo ya está registrado.");
        }

        // Create user directly as verified (email verification disabled)
        Usuario usuario = new Usuario();
        usuario.setClvUsuario(UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        usuario.setNombreusu(nombre);
        usuario.setApepatusu(apePat);
        usuario.setApematusu(apeMat);
        usuario.setCorreo(correo);
        usuario.setContrasenausu(passwordHash);
        usuario.setClvRol("ROL003");  // Visitante
        usuario.setEstadousu("ACTIVO");
        usuario.setCorreoVerificado(true);  // Directly verified

        usuarioRepository.save(usuario);
        return new RegistroUsuarioResponse(true, "Visitante registrado correctamente.");
    }

    /** Reenvío de código. Invalida el anterior. Respuesta siempre genérica. */
    @Transactional
    public RegistroUsuarioResponse solicitarCodigo(String correoCrudo) {

        if (correoCrudo == null || correoCrudo.isBlank()) {
            return respuestaGenerica();
        }

        String correo = normalizar(correoCrudo);
        Optional<Usuario> existente = usuarioRepository.findByCorreo(correo);

        if (existente.isPresent() && !esVisitanteSinVerificar(existente.get())) {
            return respuestaGenerica();
        }

        Optional<VerificacionCorreo> pendiente = repository
                .findFirstByCorreoAndPasswordHashIsNotNullAndEstadoNotOrderByFechaCreacionDesc(
                        correo, "VERIFICADO");

        if (pendiente.isPresent()) {
            emitirCodigo(correo, pendiente.get());
        } else if (existente.isPresent()) {
            emitirCodigo(correo, null);
        }

        return respuestaGenerica();
    }

    @Transactional
    public RegistroUsuarioResponse confirmarCodigo(String correoCrudo, String codigo) {

        RegistroUsuarioResponse invalido = new RegistroUsuarioResponse(false, MENSAJE_CODIGO_INVALIDO);

        if (correoCrudo == null || codigo == null || !codigo.trim().matches("^\\d{6}$")) {
            return invalido;
        }

        String correo = normalizar(correoCrudo);

        Optional<VerificacionCorreo> vigente =
                repository.findFirstByCorreoAndEstadoOrderByFechaCreacionDesc(correo, "PENDIENTE");
        if (vigente.isEmpty()) {
            return invalido;
        }

        VerificacionCorreo verificacion = vigente.get();

        if (verificacion.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            verificacion.setEstado("INVALIDADO");
            repository.save(verificacion);
            return invalido;
        }

        if (verificacion.getIntentos() >= MAX_INTENTOS) {
            verificacion.setEstado("INVALIDADO");
            repository.save(verificacion);
            return new RegistroUsuarioResponse(false, "Demasiados intentos. Solicita un nuevo código.");
        }

        if (!passwordEncoder.matches(codigo.trim(), verificacion.getCodigoHash())) {
            verificacion.setIntentos(verificacion.getIntentos() + 1);
            if (verificacion.getIntentos() >= MAX_INTENTOS) {
                verificacion.setEstado("INVALIDADO");
            }
            repository.save(verificacion);
            return invalido;
        }

        Optional<Usuario> existente = usuarioRepository.findByCorreo(correo);
        boolean aplicado = verificacion.esRegistroPendiente()
                ? aplicarRegistro(verificacion, correo, existente)
                : aplicarVerificacion(existente);

        if (!aplicado) {
            verificacion.setEstado("INVALIDADO");
            repository.save(verificacion);
            return invalido;
        }

        verificacion.setEstado("VERIFICADO");
        repository.save(verificacion);

        return new RegistroUsuarioResponse(true, "Correo verificado correctamente.");
    }

    /**
     * Elimina solo filas de verificacion_correo (códigos y registros pendientes) con más de
     * 24 h. Nunca borra usuarios; las cuentas verificadas y sus registros no se ven afectados.
     */
    // @Scheduled(fixedDelay = 3_600_000, initialDelay = 60_000)
    @Transactional
    public void limpiarVerificacionesVencidas() {
        repository.eliminarAnterioresA(LocalDateTime.now().minusHours(HORAS_RETENCION));
    }

    private boolean aplicarRegistro(VerificacionCorreo datos, String correo, Optional<Usuario> existente) {
        Usuario usuario;

        if (existente.isPresent()) {
            if (!esVisitanteSinVerificar(existente.get())) {
                return false;
            }
            // Cuenta anterior sin verificar: se conserva su clave y sus registros.
            usuario = existente.get();
        } else {
            usuario = new Usuario();
            usuario.setClvUsuario(generarClvUsuarioUnica());
            usuario.setCorreo(correo);
            usuario.setMatriculausu(null);
            usuario.setClvRol("ROL003");
            usuario.setEstadousu("ACTIVO");
        }

        usuario.setNombreusu(datos.getNombreusu());
        usuario.setApepatusu(datos.getApepatusu());
        usuario.setApematusu(datos.getApematusu() == null ? "" : datos.getApematusu());
        usuario.setContrasenausu(datos.getPasswordHash());
        usuario.setCorreoVerificado(true);
        usuarioRepository.save(usuario);
        return true;
    }

    private boolean aplicarVerificacion(Optional<Usuario> existente) {
        if (existente.isEmpty() || !esVisitanteSinVerificar(existente.get())) {
            return false;
        }
        Usuario usuario = existente.get();
        usuario.setCorreoVerificado(true);
        usuarioRepository.save(usuario);
        return true;
    }

    private void emitirCodigo(String correo, VerificacionCorreo datos) {
        LocalDateTime ahora = LocalDateTime.now();

        Optional<VerificacionCorreo> ultima = repository.findFirstByCorreoOrderByFechaCreacionDesc(correo);
        if (ultima.isPresent()
                && ultima.get().getFechaCreacion().plusSeconds(SEGUNDOS_ENTRE_ENVIOS).isAfter(ahora)) {
            return;
        }

        if (repository.countByCorreoAndFechaCreacionAfter(correo, ahora.minusHours(1)) >= MAX_ENVIOS_POR_HORA) {
            return;
        }

        // Solo el código más reciente es válido.
        List<VerificacionCorreo> pendientes = repository.findByCorreoAndEstado(correo, "PENDIENTE");
        pendientes.forEach(v -> v.setEstado("INVALIDADO"));
        repository.saveAll(pendientes);

        String codigo = String.format("%06d", random.nextInt(1_000_000));

        VerificacionCorreo nueva = new VerificacionCorreo();
        nueva.setCorreo(correo);
        nueva.setCodigoHash(passwordEncoder.encode(codigo));
        nueva.setFechaCreacion(ahora);
        nueva.setFechaExpiracion(ahora.plusMinutes(VIGENCIA_MINUTOS));
        if (datos != null) {
            nueva.setNombreusu(datos.getNombreusu());
            nueva.setApepatusu(datos.getApepatusu());
            nueva.setApematusu(datos.getApematusu());
            nueva.setPasswordHash(datos.getPasswordHash());
        }

        // Si el envío falla el código no sirve de nada: se invalida y se conserva el registro
        // pendiente para poder reenviar tras el intervalo mínimo.
        if (!correoService.enviarCodigoVerificacion(correo, codigo, VIGENCIA_MINUTOS)) {
            nueva.setEstado("INVALIDADO");
        }
        repository.save(nueva);
    }

    private boolean esVisitanteSinVerificar(Usuario u) {
        return "ROL003".equals(u.getClvRol())
                && "ACTIVO".equalsIgnoreCase(u.getEstadousu())
                && !u.isCorreoVerificado();
    }

    private RegistroUsuarioResponse respuestaGenerica() {
        return new RegistroUsuarioResponse(true, MENSAJE_SOLICITUD);
    }

    private String normalizar(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    private String generarClvUsuarioUnica() {
        String clv;
        do {
            clv = "USR" + UUID.randomUUID().toString().replace("-", "").substring(0, 7).toUpperCase();
        } while (usuarioRepository.existsById(clv));
        return clv;
    }
}

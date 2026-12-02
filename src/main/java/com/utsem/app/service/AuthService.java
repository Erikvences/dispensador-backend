
package com.utsem.app.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.utsem.app.dto.LoginRequest;
import com.utsem.app.dto.LoginResponse;
import com.utsem.app.model.Usuario;
import com.utsem.app.repository.RegistroConsumoRepository;
import com.utsem.app.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RegistroConsumoRepository registroConsumoRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final EsperaVisitanteService esperaVisitanteService;

    @Autowired
    private BloqueoTemporalService bloqueoTemporalService;

    public AuthService(
            UsuarioRepository repository,
            RegistroConsumoRepository registroConsumoRepository,
            BCryptPasswordEncoder passwordEncoder,
            EsperaVisitanteService esperaVisitanteService) {

        this.esperaVisitanteService = esperaVisitanteService;
        this.usuarioRepository = repository;
        this.registroConsumoRepository = registroConsumoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {

        LoginResponse response = new LoginResponse();

        if (request == null || request.getMatricula() == null
                || request.getMatricula().isBlank()) {

            response.setSuccess(false);
            response.setMensaje("Ingresa tu matrícula o correo electrónico.");
            return response;
        }

        String identificador = request.getMatricula().trim();

        Optional<Usuario> usuarioOpt;

        if (identificador.contains("@")) {

            usuarioOpt = usuarioRepository.findByCorreo(
                    identificador.toLowerCase()
            );

        } else {

            usuarioOpt = usuarioRepository.findByMatriculausu(
                    identificador
            );
        }

        if (usuarioOpt.isEmpty()) {
            response.setSuccess(false);
            response.setMensaje("Usuario no encontrado.");
            return response;
        }

        Usuario usuario = usuarioOpt.get();

        if (!passwordEncoder.matches(
                request.getPassword(),
                usuario.getContrasenausu())) {

            response.setSuccess(false);
            response.setMensaje("Contraseña incorrecta.");
            return response;
        }

        if (!"ACTIVO".equalsIgnoreCase(usuario.getEstadousu())) {
            response.setSuccess(false);
            response.setMensaje("Usuario inactivo.");
            return response;
        }

        // Validación R5: Verificar si el usuario tiene un bloqueo temporal vigente
        if (bloqueoTemporalService != null && bloqueoTemporalService.estaUsuarioBloqueado(usuario.getClvUsuario())) {
            var infoBloqueo = bloqueoTemporalService.obtenerInfoBloqueo(usuario.getClvUsuario());
            response.setSuccess(false);
            response.setCodigo("USUARIO_BLOQUEADO");
            response.setBloqueado(true);
            response.setFechaFinBloqueo(infoBloqueo.getFechaFin());
            response.setMotivo(infoBloqueo.getMotivo());
            String motivo = infoBloqueo.getMotivo();
            response.setMensaje(
                "Tu cuenta ha sido bloqueada temporalmente. " +
                (motivo == null || motivo.isBlank() ? "" : "\nMotivo: " + motivo.trim() + "\n") +
                "El bloqueo vencerá el " +
                infoBloqueo.getFechaFin() + ". Contacta al administrador para más información."
            );
            return response;
        }

        // Visitantes: correo verificado y espera de 24 h tras una dispensación completada
        if ("ROL003".equals(usuario.getClvRol())) {

            if (!usuario.isCorreoVerificado()) {
                response.setSuccess(false);
                response.setCodigo("EMAIL_NO_VERIFICADO");
                response.setMensaje("Debes verificar tu correo electrónico para iniciar sesión.");
                return response;
            }

            var finEspera = esperaVisitanteService.fechaFinEspera(usuario.getClvUsuario());

            if (finEspera.isPresent()) {
                response.setSuccess(false);
                response.setCodigo("VISITANTE_BLOQUEO_24H");
                response.setFechaDisponibleVisitante(finEspera.get());
                response.setMensaje(
                    "Completaste una dispensación recientemente. Podrás volver a iniciar sesión a partir del " +
                    EsperaVisitanteService.formatear(finEspera.get()) + "."
                );
                return response;
            }
        }

        response.setSuccess(true);
        response.setNombre(
                usuario.getNombreusu() + " " +
                usuario.getApepatusu()
        );
        response.setRol(usuario.getClvRol());
        response.setClvUsuario(usuario.getClvUsuario());
        response.setMensaje("Bienvenido");

        return response;
    }
}

package com.utsem.app.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.utsem.app.dto.LoginRequest;
import com.utsem.app.model.Usuario;
import com.utsem.app.repository.RegistroConsumoRepository;
import com.utsem.app.repository.UsuarioRepository;

class AuthBloqueoMensajeTest {
    private String mensajeBloqueo(String motivo) {
        var usuarios = mock(UsuarioRepository.class);
        var encoder = mock(BCryptPasswordEncoder.class);
        var bloqueos = mock(BloqueoTemporalService.class);
        var service = new AuthService(usuarios, mock(RegistroConsumoRepository.class),
                encoder, mock(EsperaVisitanteService.class));
        ReflectionTestUtils.setField(service, "bloqueoTemporalService", bloqueos);

        var usuario = new Usuario();
        usuario.setClvUsuario("USR001");
        usuario.setEstadousu("ACTIVO");
        usuario.setContrasenausu("hash");
        when(usuarios.findByMatriculausu("123")).thenReturn(Optional.of(usuario));
        when(encoder.matches("clave", "hash")).thenReturn(true);
        when(bloqueos.estaUsuarioBloqueado("USR001")).thenReturn(true);
        when(bloqueos.obtenerInfoBloqueo("USR001")).thenReturn(
                new BloqueoTemporalService.BloqueoTemporalDTO("BLQ001", LocalDateTime.of(2026, 12, 6, 8, 0), motivo));

        var request = new LoginRequest();
        request.setMatricula("123");
        request.setPassword("clave");
        var response = service.login(request);
        assertFalse(response.isSuccess());
        return response.getMensaje();
    }

    @Test
    void muestraMotivoRegistradoEnElMensaje() {
        String mensaje = mensajeBloqueo("Tres incidencias por retiro repetido");
        assertTrue(mensaje.contains("Motivo: Tres incidencias por retiro repetido"));
        assertTrue(mensaje.contains("El bloqueo vencerá el"));
    }

    @Test
    void conservaMensajeSiNoHayMotivo() {
        String mensaje = mensajeBloqueo(null);
        assertTrue(mensaje.contains("bloqueada temporalmente"));
        assertFalse(mensaje.contains("Motivo:"));
    }
}

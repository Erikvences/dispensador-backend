package com.utsem.app.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.utsem.app.dto.RegistroUsuarioResponse;
import com.utsem.app.model.RegistroConsumo;
import com.utsem.app.model.Usuario;
import com.utsem.app.model.VerificacionCorreo;
import com.utsem.app.repository.RegistroConsumoRepository;
import com.utsem.app.repository.UsuarioRepository;
import com.utsem.app.repository.VerificacionCorreoRepository;

class VisitanteFlujoTest {

    private static final String CORREO = "v@test.com";

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);

    private RegistroConsumoRepository consumos;
    private UsuarioRepository usuarios;
    private VerificacionCorreoRepository verificaciones;
    private CorreoService correo;
    private VerificacionCorreoService servicio;

    @BeforeEach
    void setUp() {
        consumos = mock(RegistroConsumoRepository.class);
        usuarios = mock(UsuarioRepository.class);
        verificaciones = mock(VerificacionCorreoRepository.class);
        correo = mock(CorreoService.class);
        when(correo.enviarCodigoVerificacion(anyString(), anyString(), anyInt())).thenReturn(true);
        servicio = new VerificacionCorreoService(usuarios, verificaciones, encoder, correo);
    }

    private RegistroConsumo consumo(LocalDateTime cuando) {
        RegistroConsumo r = new RegistroConsumo();
        r.setFecha(cuando.toLocalDate());
        r.setHora(cuando.toLocalTime());
        return r;
    }

    private Usuario legado(boolean verificado) {
        Usuario u = new Usuario();
        u.setClvUsuario("USR1");
        u.setCorreo(CORREO);
        u.setClvRol("ROL003");
        u.setEstadousu("ACTIVO");
        u.setCorreoVerificado(verificado);
        return u;
    }

    // ---- 24 h ----

    @Test
    void esperaTerminaExactamente24HorasDespues() {
        EsperaVisitanteService espera = new EsperaVisitanteService(consumos);

        when(consumos.findFirstByClvUsuarioAndEstadoOrderByFechaDescHoraDesc("USR1", "COMPLETADA"))
                .thenReturn(Optional.of(consumo(LocalDateTime.now().minusHours(24).plusSeconds(5))));
        assertTrue(espera.fechaFinEspera("USR1").isPresent());

        when(consumos.findFirstByClvUsuarioAndEstadoOrderByFechaDescHoraDesc("USR1", "COMPLETADA"))
                .thenReturn(Optional.of(consumo(LocalDateTime.now().minusHours(24).minusSeconds(5))));
        assertTrue(espera.fechaFinEspera("USR1").isEmpty());
    }

    @Test
    void sinDispensacionCompletadaNoHayEspera() {
        EsperaVisitanteService espera = new EsperaVisitanteService(consumos);
        when(consumos.findFirstByClvUsuarioAndEstadoOrderByFechaDescHoraDesc("USR1", "COMPLETADA"))
                .thenReturn(Optional.empty());
        assertTrue(espera.fechaFinEspera("USR1").isEmpty());
    }

    // ---- registro pendiente ----

    private String registrarYObtenerCodigo() {
        servicio.registrarPendiente("Ana", "Perez", "", CORREO, "HASH");
        ArgumentCaptor<String> codigo = ArgumentCaptor.forClass(String.class);
        verify(correo).enviarCodigoVerificacion(eq(CORREO), codigo.capture(), anyInt());
        return codigo.getValue();
    }

    private VerificacionCorreo guardada() {
        ArgumentCaptor<VerificacionCorreo> c = ArgumentCaptor.forClass(VerificacionCorreo.class);
        verify(verificaciones, atLeastOnce()).save(c.capture());
        VerificacionCorreo v = c.getValue();
        when(verificaciones.findFirstByCorreoAndEstadoOrderByFechaCreacionDesc(CORREO, "PENDIENTE"))
                .thenReturn(Optional.of(v));
        return v;
    }

    @Test
    void registroNoCreaUsuarioHastaConfirmarCodigo() {
        String codigo = registrarYObtenerCodigo();
        VerificacionCorreo v = guardada();

        verify(usuarios, never()).save(any());
        assertNotEquals(codigo, v.getCodigoHash());
        assertNull(v.getClvUsuario());

        assertTrue(servicio.confirmarCodigo(CORREO, codigo).isSuccess());

        ArgumentCaptor<Usuario> u = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(u.capture());
        assertEquals("ROL003", u.getValue().getClvRol());
        assertEquals(CORREO, u.getValue().getCorreo());
        assertEquals("HASH", u.getValue().getContrasenausu());
        assertTrue(u.getValue().isCorreoVerificado());
        assertEquals("VERIFICADO", v.getEstado());
    }

    @Test
    void codigoIncorrectoLimitaIntentosYNoCreaCuenta() {
        String codigo = registrarYObtenerCodigo();
        VerificacionCorreo v = guardada();
        String malo = codigo.equals("000000") ? "111111" : "000000";

        for (int i = 0; i < 5; i++) {
            assertFalse(servicio.confirmarCodigo(CORREO, malo).isSuccess());
        }

        assertEquals("INVALIDADO", v.getEstado());
        assertFalse(servicio.confirmarCodigo(CORREO, codigo).isSuccess());
        verify(usuarios, never()).save(any());
    }

    @Test
    void codigoExpiradoSeRechaza() {
        String codigo = registrarYObtenerCodigo();
        VerificacionCorreo v = guardada();
        v.setFechaExpiracion(LocalDateTime.now().minusSeconds(1));

        assertFalse(servicio.confirmarCodigo(CORREO, codigo).isSuccess());
        verify(usuarios, never()).save(any());
    }

    @Test
    void nuevoRegistroInvalidaElCodigoAnterior() {
        VerificacionCorreo anterior = new VerificacionCorreo();
        anterior.setEstado("PENDIENTE");
        when(verificaciones.findByCorreoAndEstado(CORREO, "PENDIENTE"))
                .thenReturn(new ArrayList<>(List.of(anterior)));

        servicio.registrarPendiente("Otro", "Atacante", "", CORREO, "HASH2");

        assertEquals("INVALIDADO", anterior.getEstado());
    }

    @Test
    void smtpFallidoInvalidaElCodigoYRespuestaEsGenerica() {
        when(correo.enviarCodigoVerificacion(anyString(), anyString(), anyInt())).thenReturn(false);

        RegistroUsuarioResponse r = servicio.registrarPendiente("Ana", "Perez", "", CORREO, "HASH");

        assertTrue(r.isSuccess());
        assertEquals(VerificacionCorreoService.MENSAJE_SOLICITUD, r.getMensaje());
        assertEquals("INVALIDADO", guardada().getEstado());
        verify(usuarios, never()).save(any());
    }

    @Test
    void limitePorHoraEnBackendNoEnviaYNoRevelaExistencia() {
        when(verificaciones.countByCorreoAndFechaCreacionAfter(anyString(), any())).thenReturn(5L);
        when(usuarios.findByCorreo(CORREO)).thenReturn(Optional.of(legado(true)));

        RegistroUsuarioResponse existente = servicio.registrarPendiente("A", "B", "", CORREO, "H");
        RegistroUsuarioResponse nuevo = servicio.registrarPendiente("A", "B", "", "nadie@test.com", "H");

        verify(correo, never()).enviarCodigoVerificacion(anyString(), anyString(), anyInt());
        assertEquals(existente.getMensaje(), nuevo.getMensaje());
    }

    @Test
    void intervaloMinimoEntreEnviosSeAplica() {
        VerificacionCorreo reciente = new VerificacionCorreo();
        reciente.setFechaCreacion(LocalDateTime.now().minusSeconds(10));
        when(verificaciones.findFirstByCorreoOrderByFechaCreacionDesc(CORREO)).thenReturn(Optional.of(reciente));

        servicio.registrarPendiente("A", "B", "", CORREO, "H");

        verify(correo, never()).enviarCodigoVerificacion(anyString(), anyString(), anyInt());
    }

    @Test
    void usuarioVerificadoNoSePuedeSobrescribirNiRecibeCodigo() {
        Usuario real = legado(true);
        when(usuarios.findByCorreo(CORREO)).thenReturn(Optional.of(real));

        servicio.registrarPendiente("Atacante", "X", "", CORREO, "HASH_ATACANTE");

        verify(correo, never()).enviarCodigoVerificacion(anyString(), anyString(), anyInt());
        verify(usuarios, never()).save(any());
        assertNotEquals("HASH_ATACANTE", real.getContrasenausu());
    }

    @Test
    void visitanteLegadoSinVerificarSeVerificaConservandoSuClave() {
        Usuario viejo = legado(false);
        when(usuarios.findByCorreo(CORREO)).thenReturn(Optional.of(viejo));

        servicio.solicitarCodigo(CORREO);
        ArgumentCaptor<String> codigo = ArgumentCaptor.forClass(String.class);
        verify(correo).enviarCodigoVerificacion(eq(CORREO), codigo.capture(), anyInt());
        guardada();

        assertTrue(servicio.confirmarCodigo(CORREO, codigo.getValue()).isSuccess());
        assertTrue(viejo.isCorreoVerificado());
        assertEquals("USR1", viejo.getClvUsuario());
    }
}

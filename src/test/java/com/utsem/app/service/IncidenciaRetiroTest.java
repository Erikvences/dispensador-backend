package com.utsem.app.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.utsem.app.controller.AdminController;
import com.utsem.app.dto.FinalizarSesionRequest;
import com.utsem.app.model.Dispensador;
import com.utsem.app.model.Incidencia;
import com.utsem.app.model.SesionQR;
import com.utsem.app.model.Usuario;
import com.utsem.app.repository.DispensadorRepository;
import com.utsem.app.repository.IncidenciaRepository;
import com.utsem.app.repository.RegistroConsumoRepository;
import com.utsem.app.repository.SesionQRRepository;
import com.utsem.app.repository.UsuarioRepository;

class IncidenciaRetiroTest {
    private final SesionQRRepository sesiones = mock(SesionQRRepository.class);
    private final RegistroConsumoRepository consumos = mock(RegistroConsumoRepository.class);
    private final DispensadorRepository dispensadores = mock(DispensadorRepository.class);
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final IncidenciaRepository incidencias = mock(IncidenciaRepository.class);
    private final NotificacionService notificaciones = mock(NotificacionService.class);
    private final IncidenciaService incidenciaService = new IncidenciaService();
    private final AtomicReference<Incidencia> guardada = new AtomicReference<>();
    private SesionQRService service;
    private SesionQR sesion;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(incidenciaService, "incidenciaRepository", incidencias);
        service = new SesionQRService(sesiones, dispensadores, consumos,
                usuarios, notificaciones, incidenciaService,
                mock(BloqueoTemporalService.class), mock(EsperaVisitanteService.class));
        sesion = new SesionQR();
        sesion.setClvSesion("SQ001");
        sesion.setClvUsuario("USR001");
        sesion.setClvDispensador("DIS001");
        sesion.setLitros(1.0);
        sesion.setEstado("EN_PROCESO");
        when(sesiones.findByTokenQRForUpdate("token")).thenReturn(Optional.of(sesion));
        when(sesiones.findByTokenQR("token")).thenReturn(Optional.of(sesion));
        when(incidencias.findByClvSesionQrAndTipoIncidencia("SQ001", "RETIRO_REPETIDO_BOTELLA"))
                .thenAnswer(invocation -> Optional.ofNullable(guardada.get()));
        when(incidencias.save(any(Incidencia.class))).thenAnswer(invocation -> {
            Incidencia incidencia = invocation.getArgument(0);
            guardada.set(incidencia);
            return incidencia;
        });
    }

    private FinalizarSesionRequest request(String estado, String motivo, double litros) {
        var request = new FinalizarSesionRequest();
        request.setTokenQR("token");
        request.setEstadoProceso(estado);
        request.setMotivo(motivo);
        request.setLitrosReales(litros);
        request.setTiempoDispensacion(0);
        request.setPulsosSensor(0);
        return request;
    }

    @Test
    void segundaRetiradaSeRegistraUnaVezYSeConsultaPorUsuario() {
        var request = request("CANCELADA", "RETIRO_REPETIDO_BOTELLA", 0);
        assertTrue(service.finalizarSesion(request).isSuccess());
        assertTrue(service.finalizarSesion(request).isSuccess());
        assertEquals("CANCELADA", sesion.getEstado());
        assertEquals("USR001", guardada.get().getClvUsuario());
        assertEquals("SQ001", guardada.get().getClvSesionQr());
        var estado = service.obtenerEstadoSesion("token");
        assertEquals("CANCELADA", estado.getEstado());
        assertEquals("RETIRO_REPETIDO_BOTELLA", estado.getMotivo());
        assertNull(estado.getTokenQR());
        assertTrue(guardada.get().getClvIncidencia().matches("INC[0-9A-F]{7}"));
        verify(incidencias, times(1)).save(any(Incidencia.class));
        verify(notificaciones, times(1)).crear(eq("SESION_CANCELADA"), anyString());
        when(incidencias.findByClvUsuarioOrderByFechaRegistroDesc("USR001"))
                .thenReturn(List.of(guardada.get()));
        var controller = new AdminController(mock(AdminService.class), incidenciaService,
                mock(BloqueoTemporalService.class));
        assertEquals(List.of(guardada.get()), controller.consultarIncidenciasUsuario("USR001").getBody());
    }

    @Test
    void cancelacionSinMotivoNoRegistraIncidenciaYEsIdempotente() {
        var request = request("CANCELADA", null, 0);
        assertTrue(service.finalizarSesion(request).isSuccess());
        assertTrue(service.finalizarSesion(request).isSuccess());
        assertEquals("CANCELADA", service.obtenerEstadoSesion("token").getEstado());
        assertNull(service.obtenerEstadoSesion("token").getMotivo());
        verify(incidencias, never()).save(any(Incidencia.class));
        verify(notificaciones, times(1)).crear(eq("SESION_CANCELADA"), anyString());
    }

    @Test
    void noPuedeCambiarMotivoDeCancelacionAnterior() {
        assertTrue(service.finalizarSesion(request("CANCELADA", null, 0)).isSuccess());
        assertFalse(service.finalizarSesion(request("CANCELADA", "RETIRO_REPETIDO_BOTELLA", 0)).isSuccess());
        verify(incidencias, never()).save(any(Incidencia.class));
    }

    @Test
    void completadaConCeroLitrosYCancelacionConValoresInvalidosSeRechazan() {
        assertFalse(service.finalizarSesion(request("COMPLETADA", null, 0)).isSuccess());
        assertFalse(service.finalizarSesion(request("CANCELADA", null, -1)).isSuccess());
        assertFalse(service.finalizarSesion(request("CANCELADA", null, Double.NaN)).isSuccess());
        verify(sesiones, never()).save(any(SesionQR.class));
    }

    @Test
    void noCancelaSesionEnEstadoTerminalDiferente() {
        sesion.setEstado("EXPIRADA");
        assertFalse(service.finalizarSesion(request("CANCELADA", "RETIRO_REPETIDO_BOTELLA", 0)).isSuccess());
        verify(incidencias, never()).save(any(Incidencia.class));
        verify(notificaciones, never()).crear(anyString(), anyString());
    }

    @Test
    void noRegistraRetiroRepetidoSiLaSesionEstaEnPausa() {
        sesion.setEstado("EN_PAUSA");
        assertFalse(service.finalizarSesion(request("CANCELADA", "RETIRO_REPETIDO_BOTELLA", 0)).isSuccess());
        verify(incidencias, never()).save(any(Incidencia.class));
        verify(notificaciones, never()).crear(anyString(), anyString());
    }

    @Test
    void pausaReanudacionYFinalizacionNormalNoRegistranIncidencia() {
        assertTrue(service.pausarSesion("token").isSuccess());
        assertTrue(service.reanudarSesion("token").isSuccess());
        var usuario = new Usuario();
        usuario.setClvRol("ROL002");
        when(usuarios.findByClvUsuarioForUpdate("USR001")).thenReturn(Optional.of(usuario));
        var dispensador = new Dispensador();
        dispensador.setCapacidadLitros(10.0);
        dispensador.setVolumenActual(8.0);
        when(dispensadores.findByIdForUpdate("DIS001")).thenReturn(Optional.of(dispensador));
        assertTrue(service.finalizarSesion(request("COMPLETADA", null, 1)).isSuccess());
        assertEquals("UTILIZADA", sesion.getEstado());
        assertEquals("UTILIZADA", service.obtenerEstadoSesion("token").getEstado());
        assertNull(service.obtenerEstadoSesion("token").getMotivo());
        verify(incidencias, never()).save(any(Incidencia.class));
    }

    @Test
    void estadoConsultaLaSesionExactaYRechazaTokensDesconocidos() {
        sesion.setEstado("EN_PAUSA");
        assertEquals("EN_PAUSA", service.obtenerEstadoSesion("token").getEstado());
        assertFalse(service.obtenerEstadoSesion("otro-token").isSuccess());
        assertFalse(service.obtenerEstadoSesion("").isSuccess());
    }
}

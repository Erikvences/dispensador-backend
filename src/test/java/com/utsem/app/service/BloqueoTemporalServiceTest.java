package com.utsem.app.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import com.utsem.app.model.BloqueoTemporal;
import com.utsem.app.model.Notificacion;
import com.utsem.app.repository.BloqueoTemporalRepository;

class BloqueoTemporalServiceTest {
    @Test
    void creaBloqueoConClaveValidaYRegistraAdministradorYNotificacion() {
        var repository = mock(BloqueoTemporalRepository.class);
        var notificaciones = mock(NotificacionService.class);
        var service = new BloqueoTemporalService();
        ReflectionTestUtils.setField(service, "bloqueoRepository", repository);
        ReflectionTestUtils.setField(service, "notificacionService", notificaciones);
        when(repository.existsById(anyString())).thenReturn(true, false);
        when(repository.save(any(BloqueoTemporal.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BloqueoTemporal bloqueo = service.crearBloqueo("USR2154B24", "USR001", "Tres incidencias");

        var claves = ArgumentCaptor.forClass(String.class);
        verify(repository, times(2)).existsById(claves.capture());
        assertTrue(bloqueo.getClvBloqueo().matches("BLQ[0-9A-F]{7}"));
        assertEquals(claves.getAllValues().get(1), bloqueo.getClvBloqueo());
        assertEquals("USR001", bloqueo.getClvAdmin());
        assertEquals("USR2154B24", bloqueo.getClvUsuario());
        assertEquals(bloqueo.getFechaInicio().plusDays(7), bloqueo.getFechaFin());
        var notificacion = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificaciones).guardarNotificacion(notificacion.capture());
        assertEquals("USR2154B24", notificacion.getValue().getClvUsuario());
    }
}

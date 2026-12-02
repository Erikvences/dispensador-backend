package com.utsem.app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.utsem.app.dto.NotificacionesResponse;
import com.utsem.app.model.Notificacion;
import com.utsem.app.service.NotificacionService;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService service;

    public NotificacionController(NotificacionService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<NotificacionesResponse> obtenerNotificaciones() {
        return ResponseEntity.ok(service.obtenerNotificaciones());
    }

    @GetMapping("/usuario/{clvUsuario}")
    public ResponseEntity<List<Notificacion>> obtenerNotificacionesUsuario(
            @PathVariable String clvUsuario) {
        return ResponseEntity.ok(service.obtenerNotificacionesDelUsuario(clvUsuario));
    }

    @GetMapping("/usuario/{clvUsuario}/no-leidas")
    public ResponseEntity<Long> contarNoLeidasUsuario(@PathVariable String clvUsuario) {
        return ResponseEntity.ok(service.contarNotificacionesNoLeidas(clvUsuario));
    }

    @PutMapping("/{id}/leer")
    public ResponseEntity<Void> marcarComoLeida(@PathVariable Long id) {
        service.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }
}

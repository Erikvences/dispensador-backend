package com.utsem.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.utsem.app.model.BloqueoTemporal;
import com.utsem.app.service.BloqueoTemporalService;

@RestController
@RequestMapping("/api/bloqueos")
public class BloqueoController {

    private final BloqueoTemporalService bloqueoTemporalService;

    public BloqueoController(BloqueoTemporalService bloqueoTemporalService) {
        this.bloqueoTemporalService = bloqueoTemporalService;
    }

    @GetMapping("/usuario/{clvUsuario}")
    public ResponseEntity<?> obtenerEstadoBloqueo(
            @PathVariable String clvUsuario) {

        var bloqueo = bloqueoTemporalService.obtenerBloqueoVigente(clvUsuario);
        
        if (bloqueo.isEmpty()) {
            return ResponseEntity.ok().body(new Object() {
                public String estado = "LIBRE";
                public String mensaje = "No hay bloqueo vigente";
            });
        }

        BloqueoTemporal b = bloqueo.get();
        return ResponseEntity.ok(new Object() {
            public String estado = b.getEstado();
            public String clvUsuario = b.getClvUsuario();
            public java.time.LocalDateTime fechaFin = b.getFechaFin();
        });
    }
}

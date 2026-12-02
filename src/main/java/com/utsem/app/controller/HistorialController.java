package com.utsem.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.utsem.app.dto.ConsumoResumenDTO;
import com.utsem.app.model.BloqueoTemporal;
import com.utsem.app.service.BloqueoTemporalService;
import com.utsem.app.service.ReporteService;

@RestController
@RequestMapping("/api/historial")
public class HistorialController {

    private final ReporteService reporteService;
    private final BloqueoTemporalService bloqueoTemporalService;

    public HistorialController(ReporteService reporteService, BloqueoTemporalService bloqueoTemporalService) {
        this.reporteService = reporteService;
        this.bloqueoTemporalService = bloqueoTemporalService;
    }

    @GetMapping("/usuario/{clvUsuario}/resumen")
    public ResponseEntity<ConsumoResumenDTO> obtenerConsumoResumen(
            @PathVariable String clvUsuario) {

        return ResponseEntity.ok(
            reporteService.obtenerConsumoResumen(clvUsuario)
        );
    }
}


package com.utsem.app.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.utsem.app.dto.ConsumoResumenDTO;
import com.utsem.app.dto.ReporteDTO;
import com.utsem.app.model.BloqueoTemporal;
import com.utsem.app.service.BloqueoTemporalService;
import com.utsem.app.service.ReporteService;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService reporteService;
    private final BloqueoTemporalService bloqueoTemporalService;

    public ReporteController(ReporteService reporteService, BloqueoTemporalService bloqueoTemporalService) {
        this.reporteService = reporteService;
        this.bloqueoTemporalService = bloqueoTemporalService;
    }

    @GetMapping
    public ResponseEntity<ReporteDTO> obtenerReporte(

            @RequestParam String periodo,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaInicial,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaFinal) {

        return ResponseEntity.ok(
            reporteService.obtenerReporte(
                periodo,
                fechaInicial,
                fechaFinal
            )
        );
    }
}


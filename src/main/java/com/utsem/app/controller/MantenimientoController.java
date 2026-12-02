package com.utsem.app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.utsem.app.dto.MantenimientoDTO;
import com.utsem.app.service.MantenimientoService;

@RestController
@RequestMapping("/api/mantenimientos")
public class MantenimientoController {

    private final MantenimientoService service;

    public MantenimientoController(MantenimientoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<MantenimientoDTO>> obtenerMantenimientos() {
        List<MantenimientoDTO> mantenimientos = service.obtenerUltimosMantenimientos();
        return ResponseEntity.ok(mantenimientos);
    }
}

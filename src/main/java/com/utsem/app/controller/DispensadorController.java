package com.utsem.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.utsem.app.dto.ActualizarNivelRequest;
import com.utsem.app.dto.DispensadorRequest;
import com.utsem.app.dto.DispensadorResponse;
import com.utsem.app.dto.ConfiguracionDispensadorDTO;
import com.utsem.app.model.Dispensador;
import com.utsem.app.service.DispensadorService;

import jakarta.validation.Valid;

@RestController
public class DispensadorController {

    private final DispensadorService service;

    public DispensadorController(DispensadorService service) {
        this.service = service;
    }

    @GetMapping("/api/dispensador")
    public ResponseEntity<DispensadorResponse> obtenerDispensador() {

        Dispensador d = service.obtenerDispensador();

        if (d == null) {
            return ResponseEntity.notFound().build();
        }

        DispensadorResponse resp = new DispensadorResponse();
        resp.setNombre(d.getNombre());
        resp.setUbicacion(d.getUbicacion());
        resp.setCapacidadLitros(d.getCapacidadLitros());
        resp.setVolumenActual(d.getVolumenActual());
        resp.setEstado(d.getEstado());
        resp.setFechaActualizacion(d.getFechaActualizacion());

        return ResponseEntity.ok(resp);

    }
    
    @PutMapping("/api/dispensador/nivel")
    public ResponseEntity<?> actualizarNivel(

            @RequestBody ActualizarNivelRequest request){

        service.actualizarNivel(

                request.getVolumenActual()

        );

        return ResponseEntity.ok("Nivel actualizado");

    }

    @PutMapping("/api/dispensador")
    public ResponseEntity<DispensadorResponse> actualizarInfo(
            @Valid @RequestBody DispensadorRequest request) {

        DispensadorResponse updated = service.actualizarInformacion(request);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);

    }

    @GetMapping("/api/configuracion/dispensador")
    public ResponseEntity<ConfiguracionDispensadorDTO> obtenerConfiguracion() {
        ConfiguracionDispensadorDTO config = service.obtenerConfiguracion();
        return ResponseEntity.ok(config);
    }

    @PutMapping("/api/configuracion/dispensador")
    public ResponseEntity<ConfiguracionDispensadorDTO> actualizarConfiguracion(
            @Valid @RequestBody ConfiguracionDispensadorDTO config) {
        ConfiguracionDispensadorDTO updated = service.actualizarConfiguracion(config);
        return ResponseEntity.ok(updated);
    }

}

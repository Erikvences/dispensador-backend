package com.utsem.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.utsem.app.repository.RegistroConsumoRepository;
import com.utsem.app.repository.DispensadorRepository;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    private final RegistroConsumoRepository registroConsumoRepository;
    private final DispensadorRepository dispensadorRepository;

    public DebugController(RegistroConsumoRepository registroConsumoRepository, 
                          DispensadorRepository dispensadorRepository) {
        this.registroConsumoRepository = registroConsumoRepository;
        this.dispensadorRepository = dispensadorRepository;
    }

    @GetMapping("/counts")
    public ResponseEntity<DebugCountsResponse> obtenerCuentas() {
        long registrosConsumo = registroConsumoRepository.count();
        long dispensadores = dispensadorRepository.count();
        
        return ResponseEntity.ok(new DebugCountsResponse(registrosConsumo, dispensadores));
    }

    public static class DebugCountsResponse {
        public long registrosConsumo;
        public long dispensadores;
        
        public DebugCountsResponse(long registrosConsumo, long dispensadores) {
            this.registrosConsumo = registrosConsumo;
            this.dispensadores = dispensadores;
        }
    }
}

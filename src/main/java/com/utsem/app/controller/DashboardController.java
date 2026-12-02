package com.utsem.app.controller;

import org.springframework.web.bind.annotation.*;

import com.utsem.app.dto.DashboardResponse;
import com.utsem.app.dto.PrediccionConsumoDTO;
import com.utsem.app.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {

        this.service = service;

    }

    @GetMapping
    public DashboardResponse obtenerDashboard() {

        return service.obtenerDashboard();

    }

    @GetMapping("/prediccion-consumo")
    public PrediccionConsumoDTO obtenerPrediccionConsumo() {

        return service.obtenerPrediccionConsumo();

    }

}

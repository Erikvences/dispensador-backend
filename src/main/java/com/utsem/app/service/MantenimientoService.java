package com.utsem.app.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.utsem.app.dto.MantenimientoDTO;

@Service
public class MantenimientoService {

    public MantenimientoService() {
    }

    public List<MantenimientoDTO> obtenerUltimosMantenimientos() {
        // Por ahora retorna lista vacía
        // En el futuro, consultar tabla mantenimiento si existe en BD
        return new ArrayList<>();
    }
}

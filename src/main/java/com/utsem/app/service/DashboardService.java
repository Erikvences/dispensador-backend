package com.utsem.app.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.utsem.app.dto.*;
import com.utsem.app.model.Dispensador;
import com.utsem.app.repository.DispensadorRepository;
import com.utsem.app.repository.RegistroConsumoRepository;

@Service
public class DashboardService {

    private final DispensadorRepository dispensadorRepository;
    private final RegistroConsumoRepository registroConsumoRepository;

    public DashboardService(DispensadorRepository dispensadorRepository,
                           RegistroConsumoRepository registroConsumoRepository) {
        this.dispensadorRepository = dispensadorRepository;
        this.registroConsumoRepository = registroConsumoRepository;
    }

    public DashboardResponse obtenerDashboard() {
        DashboardResponse dashboard = new DashboardResponse();

        // Obtener datos reales del dispensador
        Dispensador dispensador = dispensadorRepository.findById("DIS001")
            .orElse(null);

        if (dispensador != null) {
            dashboard.setNivelActual(dispensador.getVolumenActual());
            dashboard.setCapacidad(dispensador.getCapacidadLitros());
            dashboard.setEstado(dispensador.getEstado());
        } else {
            // Valores por defecto si no existe dispensador
            dashboard.setNivelActual(0);
            dashboard.setCapacidad(20);
            dashboard.setEstado("No disponible");
        }

        // Obtener datos de usuarios y consumo de hoy
        LocalDate hoy = LocalDate.now();
        Long usuarios = registroConsumoRepository.obtenerUsuarios(hoy, hoy);
        Double consumoHoy = registroConsumoRepository.obtenerLitros(hoy, hoy);

        dashboard.setUsuarios(usuarios != null ? usuarios : 0);
        dashboard.setAlertas(2);
        dashboard.setConsumoHoy(consumoHoy != null ? consumoHoy : 0);

        // Gráfica de consumo semanal
        dashboard.setGrafica(new ArrayList<>());
        LocalDate hace7Dias = hoy.minusDays(7);
        
        List<Object[]> datosGrafica = registroConsumoRepository.obtenerGraficaSemana(hace7Dias, hoy);
        
        String[] diasSemana = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sab", "Dom"};
        int dayOfWeek = hoy.minusDays(6).getDayOfWeek().getValue() - 1; // 0 = Lunes
        
        for (Object[] dato : datosGrafica) {
            java.time.LocalDate fecha = (java.time.LocalDate) dato[0];
            Double litros = ((Number) dato[1]).doubleValue();
            String dia = diasSemana[(dayOfWeek++) % 7];
            dashboard.getGrafica().add(new ConsumoSemanalResponse(dia, litros.intValue()));
        }

        // Actividad reciente
        dashboard.setActividad(new ArrayList<>());
        List<Object[]> ultimaActividad = registroConsumoRepository.obtenerUltimaActividad();
        
        for (Object[] actividad : ultimaActividad) {
            String usuario = (String) actividad[0];
            Double litros = ((Number) actividad[1]).doubleValue();
            java.time.LocalDate fecha = (java.time.LocalDate) actividad[2];
            java.time.LocalTime hora = (java.time.LocalTime) actividad[3];
            
            String descripcion = usuario + " retiró " + litros + " litros";
            dashboard.getActividad().add(
                new ActividadResponse(descripcion, "Reciente", "RECARGA")
            );
        }

        return dashboard;
    }

    public PrediccionConsumoDTO obtenerPrediccionConsumo() {
        // Obtener el dispensador principal (asumiendo que existe uno con ID DIS001)
        Dispensador dispensador = dispensadorRepository.findById("DIS001")
            .orElse(null);
        
        if (dispensador == null) {
            // Retornar valores por defecto si no existe dispensador
            return new PrediccionConsumoDTO(0.0, 0.0, 0.0, "No disponible");
        }
        
        // Obtener el consumo promedio diario de los últimos 7 días
        LocalDate fechaHoy = LocalDate.now();
        LocalDate hace7Dias = fechaHoy.minusDays(7);
        
        Double litrosConsumidos7Dias = registroConsumoRepository
            .obtenerLitros(hace7Dias, fechaHoy);
        
        if (litrosConsumidos7Dias == null) {
            litrosConsumidos7Dias = 0.0;
        }
        
        double consumoPromedioDia = litrosConsumidos7Dias / 7.0;
        double aguaDisponible = dispensador.getVolumenActual();
        double diasDisponibilidad = consumoPromedioDia > 0 
            ? aguaDisponible / consumoPromedioDia 
            : 0;
        
        String estado;
        if (diasDisponibilidad > 7) {
            estado = "Óptimo";
        } else if (diasDisponibilidad > 3) {
            estado = "Normal";
        } else if (diasDisponibilidad > 1) {
            estado = "Bajo";
        } else {
            estado = "Crítico";
        }
        
        return new PrediccionConsumoDTO(
            Math.round(consumoPromedioDia * 100.0) / 100.0,
            Math.round(aguaDisponible * 100.0) / 100.0,
            Math.round(diasDisponibilidad * 100.0) / 100.0,
            estado
        );
    }

}
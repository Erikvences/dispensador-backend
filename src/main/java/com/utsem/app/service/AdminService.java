package com.utsem.app.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.utsem.app.dto.DashboardAdminResponse;
import com.utsem.app.dto.HistorialConsumoDTO;
import com.utsem.app.model.Dispensador;
import com.utsem.app.repository.DispensadorRepository;
import com.utsem.app.repository.RegistroConsumoRepository;
import com.utsem.app.repository.UsuarioRepository;
import com.utsem.app.dto.UltimaActividadDTO;

@Service
public class AdminService {

    private final UsuarioRepository usuarioRepository;
    private final DispensadorRepository dispensadorRepository;
    private final RegistroConsumoRepository registroRepository;

    public AdminService(
            UsuarioRepository usuarioRepository,
            DispensadorRepository dispensadorRepository,
            RegistroConsumoRepository registroRepository) {

        this.usuarioRepository = usuarioRepository;
        this.dispensadorRepository = dispensadorRepository;
        this.registroRepository = registroRepository;

    }

    public DashboardAdminResponse obtenerDashboard() {

        DashboardAdminResponse response = new DashboardAdminResponse();

        Dispensador dispensador =
                dispensadorRepository.findById("DIS001").orElse(null);

        if (dispensador != null) {

            double volumenActual = sanitizarDouble(dispensador.getVolumenActual());
            double capacidadTanque = sanitizarDouble(dispensador.getCapacidadLitros());

            response.setVolumenActual(volumenActual);

            response.setCapacidadTanque(capacidadTanque);

            int porcentaje = capacidadTanque <= 0
                    ? 0
                    : (int) ((volumenActual * 100) / capacidadTanque);

            response.setPorcentajeTanque(porcentaje);

            response.setEstadoDispensador(dispensador.getEstado());
            
            response.setFechaActualizacion(

            	    dispensador.getFechaActualizacion()

            	);

            // =============================
            // Alertas automáticas
            // =============================

            long alertas = 0;

            if ("NIVEL_BAJO".equals(dispensador.getEstado())) {

                alertas++;

            }

            if ("SIN_AGUA".equals(dispensador.getEstado())) {

                alertas++;

            }

            response.setAlertas(alertas);

        }

        response.setTotalUsuarios(

                usuarioRepository.count()

        );

        LocalDate hoy = LocalDate.now();

        response.setLitrosHoy(

                sanitizarDouble(

                        registroRepository.obtenerLitros(hoy, hoy)

                )

        );

        response.setLlenadosHoy(

                sanitizarLong(

                        registroRepository.obtenerLlenados(hoy, hoy)

                )

        );

        // =============================
        // Última actividad
        // =============================

        List<Object[]> actividad = registroRepository.obtenerUltimaActividad();

        if (!actividad.isEmpty()) {

            Object[] fila = actividad.get(0);

            UltimaActividadDTO ultima = new UltimaActividadDTO();

            ultima.setNombreUsuario((String) fila[0]);

            ultima.setLitros(((Number) fila[1]).doubleValue());

            ultima.setFecha((LocalDate) fila[2]);

            ultima.setHora((java.time.LocalTime) fila[3]);

            response.setUltimaActividad(ultima);

        }

        return response;

    }

    
    public List<HistorialConsumoDTO> obtenerHistorial(){

        return registroRepository.obtenerHistorial();

    }

    private double sanitizarDouble(Double valor) {
        if (valor == null || !Double.isFinite(valor) || valor < 0) {
            return 0.0;
        }
        return valor;
    }

    private long sanitizarLong(Long valor) {
        if (valor == null || valor < 0) {
            return 0L;
        }
        return valor;
    }
}

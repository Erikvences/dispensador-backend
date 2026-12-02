package com.utsem.app.service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.utsem.app.model.RegistroConsumo;
import com.utsem.app.repository.RegistroConsumoRepository;

/**
 * Espera de 24 horas del visitante tras una dispensación COMPLETADA.
 * La fuente de verdad es el último registroconsumo COMPLETADA (fecha + hora
 * escritas por el backend al finalizar), por lo que no hay estado duplicado.
 * Es independiente del bloqueo por incidencias (R5).
 */
@Service
public class EsperaVisitanteService {

    public static final Duration ESPERA = Duration.ofHours(24);
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static String formatear(LocalDateTime fecha) {
        return FORMATO.format(fecha);
    }

    private final RegistroConsumoRepository registroConsumoRepository;

    public EsperaVisitanteService(RegistroConsumoRepository registroConsumoRepository) {
        this.registroConsumoRepository = registroConsumoRepository;
    }

    /** Fecha/hora (hora del servidor) en que el visitante podrá volver a usar el sistema, si aún está en espera. */
    public Optional<LocalDateTime> fechaFinEspera(String clvUsuario) {
        // Primero buscar un registro COMPLETADA (prioritario)
        Optional<RegistroConsumo> completada = registroConsumoRepository
                .findFirstByClvUsuarioAndEstadoOrderByFechaDescHoraDesc(clvUsuario, "COMPLETADA");
        
        if (completada.isPresent()) {
            LocalDateTime fin = finDeEsperaLD(completada.get());
            if (fin.isAfter(LocalDateTime.now())) {
                return Optional.of(fin);
            }
        }
        
        // Si no hay COMPLETADA reciente, buscar la más reciente CANCELADA
        // (llenados cancelados por retiro también cuentan como "finalizados")
        Optional<RegistroConsumo> cancelada = registroConsumoRepository
                .findFirstByClvUsuarioAndEstadoOrderByFechaDescHoraDesc(clvUsuario, "CANCELADA");
        
        if (cancelada.isPresent()) {
            LocalDateTime fin = finDeEsperaLD(cancelada.get());
            if (fin.isAfter(LocalDateTime.now())) {
                return Optional.of(fin);
            }
        }
        
        return Optional.empty();
    }

    // fecha y hora se guardan por separado en la zona del servidor; se suman 24 h exactas de reloj
    // (instante), no 24 h de calendario, para que un cambio de horario no desplace el fin.
    private ZonedDateTime finDeEspera(RegistroConsumo registro) {
        return registro.getFecha().atTime(registro.getHora()).atZone(ZoneId.systemDefault()).plus(ESPERA);
    }

    private LocalDateTime finDeEsperaLD(RegistroConsumo registro) {
        return finDeEspera(registro).toLocalDateTime();
    }
}

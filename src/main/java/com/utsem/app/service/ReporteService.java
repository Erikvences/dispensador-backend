
package com.utsem.app.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.utsem.app.dto.ConsumoResumenDTO;
import com.utsem.app.dto.ReporteDTO;
import com.utsem.app.repository.RegistroConsumoRepository;

@Service
public class ReporteService {

    private final RegistroConsumoRepository registroRepository;

    public ReporteService(RegistroConsumoRepository registroRepository) {
        this.registroRepository = registroRepository;
    }

    public ConsumoResumenDTO obtenerConsumoResumen(String clvUsuario) {
        Double litrosTotales = Optional.ofNullable(
            registroRepository.obtenerLitrosPorUsuario(clvUsuario)
        ).orElse(0.0);

        Long totalDispensaciones = Optional.ofNullable(
            registroRepository.obtenerDispensacionesPorUsuario(clvUsuario)
        ).orElse(0L);

        return new ConsumoResumenDTO(
            litrosTotales,
            totalDispensaciones,
            registroRepository.obtenerUltimaFechaPorUsuario(clvUsuario).orElse(null)
        );
    }

    public ReporteDTO obtenerReporte(
            String periodo,
            LocalDate fechaInicial,
            LocalDate fechaFinal) {

        LocalDate hoy = LocalDate.now();

        LocalDate inicio;
        LocalDate fin;

        switch (periodo) {

            case "HOY":
                inicio = hoy;
                fin = hoy;
                break;

            case "SEMANA":
                inicio = hoy.with(DayOfWeek.MONDAY);
                fin = hoy.with(DayOfWeek.SUNDAY);
                break;

            case "MES":
                inicio = hoy.withDayOfMonth(1);
                fin = hoy.with(TemporalAdjusters.lastDayOfMonth());
                break;

            case "AÑO":
                inicio = hoy.withDayOfYear(1);
                fin = hoy.with(TemporalAdjusters.lastDayOfYear());
                break;

            case "PERSONALIZADO":

                if (fechaInicial == null || fechaFinal == null) {
                    throw new IllegalArgumentException(
                        "Debes seleccionar ambas fechas."
                    );
                }

                if (fechaInicial.isAfter(fechaFinal)) {
                    throw new IllegalArgumentException(
                        "La fecha inicial no puede ser posterior a la fecha final."
                    );
                }

                inicio = fechaInicial;
                fin = fechaFinal;
                break;

            default:
                throw new IllegalArgumentException(
                    "Periodo de reporte no válido."
                );
        }

        ReporteDTO dto = new ReporteDTO();

        // =================================
        // TARJETAS
        // =================================

        dto.setLitros(
            sanitizarDouble(
                Optional.ofNullable(
                    registroRepository.obtenerLitros(inicio, fin)
                ).orElse(0.0)
            )
        );

        dto.setLlenados(
            sanitizarLong(
                Optional.ofNullable(
                    registroRepository.obtenerLlenados(inicio, fin)
                ).orElse(0L)
            )
        );

        dto.setUsuarios(
            sanitizarLong(
                Optional.ofNullable(
                    registroRepository.obtenerUsuarios(inicio, fin)
                ).orElse(0L)
            )
        );

        dto.setTiempoPromedio(
            sanitizarDouble(
                Optional.ofNullable(
                    registroRepository.obtenerTiempoPromedio(inicio, fin)
                ).orElse(0.0)
            )
        );

        // =================================
        // ESTADOS DE DISPENSACIÓN
        // =================================

        Map<String, Long> estados = new LinkedHashMap<>();

        estados.put("completadas", 0L);
        estados.put("canceladas", 0L);
        estados.put("interrumpidas", 0L);
        estados.put("fallidas", 0L);

        List<Object[]> resultadosEstados =
            registroRepository.obtenerEstados(inicio, fin);

        for (Object[] fila : resultadosEstados) {

            if (fila[0] == null) {
                continue;
            }

            String estado = fila[0]
                .toString()
                .trim()
                .toUpperCase(Locale.ROOT);

            long cantidad = ((Number) fila[1]).longValue();

            switch (estado) {

                case "COMPLETADA":
                    estados.merge("completadas", cantidad, Long::sum);
                    break;

                case "CANCELADA":
                    estados.merge("canceladas", cantidad, Long::sum);
                    break;

                case "INTERRUMPIDA":
                    estados.merge("interrumpidas", cantidad, Long::sum);
                    break;

                case "FALLIDA":
                case "ERROR":
                    estados.merge("fallidas", cantidad, Long::sum);
                    break;

                default:
                    break;
            }
        }

        dto.setEstados(estados);

        // =================================
        // GRAFICA
        // =================================

        List<Object[]> resultados = new ArrayList<>();

        switch (periodo) {

            case "HOY":
                resultados = registroRepository.obtenerGraficaHoy(hoy);
                break;

            case "SEMANA":
                resultados = registroRepository.obtenerGraficaSemana(
                    inicio, fin
                );
                break;

            case "MES":
                resultados = registroRepository.obtenerGraficaMes(
                    hoy.getYear(), hoy.getMonthValue()
                );
                break;

            case "AÑO":
                resultados = registroRepository.obtenerGraficaAnio(
                    hoy.getYear()
                );
                break;

            case "PERSONALIZADO":
                resultados = registroRepository.obtenerGraficaPersonalizada(
                    inicio, fin
                );
                break;
        }

        List<String> labels = new ArrayList<>();
        List<Double> datos = new ArrayList<>();

        for (Object[] fila : resultados) {

            switch (periodo) {

                case "HOY":

                    Integer hora = ((Number) fila[0]).intValue();

                    labels.add(String.format("%02d:00", hora));
                    break;

                case "SEMANA":

                    LocalDate fechaSemana = (LocalDate) fila[0];

                    labels.add(
                        fechaSemana.getDayOfWeek().getDisplayName(
                            TextStyle.SHORT,
                            new Locale("es", "MX")
                        )
                    );
                    break;

                case "MES":

                    Integer dia = ((Number) fila[0]).intValue();

                    labels.add(String.valueOf(dia));
                    break;

                case "AÑO":

                    Integer mes = ((Number) fila[0]).intValue();

                    labels.add(
                        Month.of(mes).getDisplayName(
                            TextStyle.SHORT,
                            new Locale("es", "MX")
                        )
                    );
                    break;

                case "PERSONALIZADO":

                    LocalDate fecha = (LocalDate) fila[0];

                    labels.add(fecha.toString());
                    break;
            }

            datos.add(
                sanitizarDouble(((Number) fila[1]).doubleValue())
            );
        }

        dto.setLabels(labels);
        dto.setDatos(datos);

        return dto;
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

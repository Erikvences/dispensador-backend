package com.utsem.app.dto;

import java.time.LocalDateTime;

public class ConsumoResumenDTO {

    private Double litrosTotales;

    private Long totalDispensaciones;

    private LocalDateTime ultimaFecha;

    public ConsumoResumenDTO() {
    }

    public ConsumoResumenDTO(Double litrosTotales, Long totalDispensaciones, LocalDateTime ultimaFecha) {
        this.litrosTotales = litrosTotales;
        this.totalDispensaciones = totalDispensaciones;
        this.ultimaFecha = ultimaFecha;
    }

    public Double getLitrosTotales() {
        return litrosTotales;
    }

    public void setLitrosTotales(Double litrosTotales) {
        this.litrosTotales = litrosTotales;
    }

    public Long getTotalDispensaciones() {
        return totalDispensaciones;
    }

    public void setTotalDispensaciones(Long totalDispensaciones) {
        this.totalDispensaciones = totalDispensaciones;
    }

    public LocalDateTime getUltimaFecha() {
        return ultimaFecha;
    }

    public void setUltimaFecha(LocalDateTime ultimaFecha) {
        this.ultimaFecha = ultimaFecha;
    }
}

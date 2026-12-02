package com.utsem.app.dto;

public class ConfiguracionDispensadorDTO {
    private Integer nivelMinimo;
    private Integer limiteDispensaciones;
    private Long dispensacionesRealizadas;

    public ConfiguracionDispensadorDTO() {
    }

    public ConfiguracionDispensadorDTO(Integer nivelMinimo, Integer limiteDispensaciones, Long dispensacionesRealizadas) {
        this.nivelMinimo = nivelMinimo;
        this.limiteDispensaciones = limiteDispensaciones;
        this.dispensacionesRealizadas = dispensacionesRealizadas;
    }

    public Integer getNivelMinimo() {
        return nivelMinimo;
    }

    public void setNivelMinimo(Integer nivelMinimo) {
        this.nivelMinimo = nivelMinimo;
    }

    public Integer getLimiteDispensaciones() {
        return limiteDispensaciones;
    }

    public void setLimiteDispensaciones(Integer limiteDispensaciones) {
        this.limiteDispensaciones = limiteDispensaciones;
    }

    public Long getDispensacionesRealizadas() {
        return dispensacionesRealizadas;
    }

    public void setDispensacionesRealizadas(Long dispensacionesRealizadas) {
        this.dispensacionesRealizadas = dispensacionesRealizadas;
    }
}

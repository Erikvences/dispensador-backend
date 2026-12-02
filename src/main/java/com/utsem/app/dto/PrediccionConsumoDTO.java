package com.utsem.app.dto;

public class PrediccionConsumoDTO {
    private Double consumoPromedioDia;
    private Double aguaDisponible;
    private Double diasDisponibilidad;
    private String estado;

    public PrediccionConsumoDTO(Double consumoPromedioDia, Double aguaDisponible, 
                               Double diasDisponibilidad, String estado) {
        this.consumoPromedioDia = consumoPromedioDia;
        this.aguaDisponible = aguaDisponible;
        this.diasDisponibilidad = diasDisponibilidad;
        this.estado = estado;
    }

    public Double getConsumoPromedioDia() {
        return consumoPromedioDia;
    }

    public void setConsumoPromedioDia(Double consumoPromedioDia) {
        this.consumoPromedioDia = consumoPromedioDia;
    }

    public Double getAguaDisponible() {
        return aguaDisponible;
    }

    public void setAguaDisponible(Double aguaDisponible) {
        this.aguaDisponible = aguaDisponible;
    }

    public Double getDiasDisponibilidad() {
        return diasDisponibilidad;
    }

    public void setDiasDisponibilidad(Double diasDisponibilidad) {
        this.diasDisponibilidad = diasDisponibilidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}

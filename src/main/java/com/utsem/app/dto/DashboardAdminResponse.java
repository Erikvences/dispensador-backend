package com.utsem.app.dto;

import java.time.LocalDateTime;

public class DashboardAdminResponse {

    private Double volumenActual;
    private Double capacidadTanque;
    private String estadoDispensador;

    private Long totalUsuarios;
    private Long alertas;

    private Double litrosHoy;

    
    private Integer porcentajeTanque;
    private Long llenadosHoy;
    
    private UltimaActividadDTO ultimaActividad;
    
    private LocalDateTime fechaActualizacion;
    
    
    
    public LocalDateTime getFechaActualizacion() {
		return fechaActualizacion;
	}

	public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
		this.fechaActualizacion = fechaActualizacion;
	}

	public UltimaActividadDTO getUltimaActividad() {
		return ultimaActividad;
	}

	public void setUltimaActividad(UltimaActividadDTO ultimaActividad) {
		this.ultimaActividad = ultimaActividad;
	}

	public Integer getPorcentajeTanque() {
        return porcentajeTanque;
    }

    public void setPorcentajeTanque(Integer porcentajeTanque) {
        this.porcentajeTanque = porcentajeTanque;
    }

    public Long getLlenadosHoy() {
        return llenadosHoy;
    }

    public void setLlenadosHoy(Long llenadosHoy) {
        this.llenadosHoy = llenadosHoy;
    }
    public DashboardAdminResponse() {
    }

    public Double getVolumenActual() {
        return volumenActual;
    }

    public void setVolumenActual(Double volumenActual) {
        this.volumenActual = volumenActual;
    }

    public Double getCapacidadTanque() {
        return capacidadTanque;
    }

    public void setCapacidadTanque(Double capacidadTanque) {
        this.capacidadTanque = capacidadTanque;
    }

    public String getEstadoDispensador() {
        return estadoDispensador;
    }

    public void setEstadoDispensador(String estadoDispensador) {
        this.estadoDispensador = estadoDispensador;
    }

    public Long getTotalUsuarios() {
        return totalUsuarios;
    }

    public void setTotalUsuarios(Long totalUsuarios) {
        this.totalUsuarios = totalUsuarios;
    }

    public Long getAlertas() {
        return alertas;
    }

    public void setAlertas(Long alertas) {
        this.alertas = alertas;
    }

    public Double getLitrosHoy() {
        return litrosHoy;
    }

    public void setLitrosHoy(Double litrosHoy) {
        this.litrosHoy = litrosHoy;
    }

}
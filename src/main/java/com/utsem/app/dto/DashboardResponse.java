package com.utsem.app.dto;

import java.util.List;

public class DashboardResponse {

    private double nivelActual;
    private double capacidad;
    private String estado;

    private long usuarios;
    private long alertas;
    private double consumoHoy;
    

    private List<ConsumoSemanalResponse> grafica;

    private List<ActividadResponse> actividad;

    public DashboardResponse() {
    }

    public double getNivelActual() {
        return nivelActual;
    }

    public void setNivelActual(double nivelActual) {
        this.nivelActual = nivelActual;
    }

    public double getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(double capacidad) {
        this.capacidad = capacidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public long getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(long usuarios) {
        this.usuarios = usuarios;
    }

    public long getAlertas() {
        return alertas;
    }

    public void setAlertas(long alertas) {
        this.alertas = alertas;
    }

    public double getConsumoHoy() {
        return consumoHoy;
    }

    public void setConsumoHoy(double consumoHoy) {
        this.consumoHoy = consumoHoy;
    }

    public List<ConsumoSemanalResponse> getGrafica() {
        return grafica;
    }

    public void setGrafica(List<ConsumoSemanalResponse> grafica) {
        this.grafica = grafica;
    }

    public List<ActividadResponse> getActividad() {
        return actividad;
    }

    public void setActividad(List<ActividadResponse> actividad) {
        this.actividad = actividad;
    }

}
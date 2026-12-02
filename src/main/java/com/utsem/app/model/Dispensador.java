package com.utsem.app.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dispensador")
public class Dispensador {

    @Id
    @Column(name = "clv_dispensador", length = 10)
    private String clvDispensador;

    @Column(name = "nombredis", nullable = false)
    private String nombre;

    @Column(name = "ubicaciondis", nullable = false)
    private String ubicacion;

    @Column(name = "capacidadlitrosdis", nullable = false)
    private Double capacidadLitros;

    @Column(name = "volumenactualdis", nullable = false)
    private Double volumenActual;

    @Column(name = "estadodis", nullable = false)
    private String estado;

    @Column(name = "fechaactualizaciondis", nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "nivel_minimo", nullable = false, columnDefinition = "INT DEFAULT 10")
    private Integer nivelMinimo = 10;

    @Column(name = "limite_dispensaciones", nullable = false, columnDefinition = "INT DEFAULT 300")
    private Integer limiteDispensaciones = 300;

    public Dispensador() {
    }

    public String getClvDispensador() {
        return clvDispensador;
    }

    public void setClvDispensador(String clvDispensador) {
        this.clvDispensador = clvDispensador;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Double getCapacidadLitros() {
        return capacidadLitros;
    }

    public void setCapacidadLitros(Double capacidadLitros) {
        this.capacidadLitros = capacidadLitros;
    }

    public Double getVolumenActual() {
        return volumenActual;
    }

    public void setVolumenActual(Double volumenActual) {
        this.volumenActual = volumenActual;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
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

}
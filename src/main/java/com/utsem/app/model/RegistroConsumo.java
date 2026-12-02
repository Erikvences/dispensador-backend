package com.utsem.app.model;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "registroconsumo")
public class RegistroConsumo {

    @Id
    @Column(length = 10)
    private String clvRegistro;

    @Column(length = 10, nullable = false)
    private String clvUsuario;

    @Column(length = 10, nullable = false)
    private String clvDispensador;

    @Column(length = 10, nullable = false, unique = true)
    private String clvSesion;

    @Column(nullable = false)
    private Double litrosSolicitados;

    @Column(nullable = false)
    private Double litrosReales;

    @Column(nullable = false)
    private Integer tiempoDispensacion;

    @Column(nullable = false)
    private Integer pulsosSensor;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    @Column(length = 20, nullable = false)
    private String estado;

    public RegistroConsumo() {
    }

    public String getClvRegistro() {
        return clvRegistro;
    }

    public void setClvRegistro(String clvRegistro) {
        this.clvRegistro = clvRegistro;
    }

    public String getClvUsuario() {
        return clvUsuario;
    }

    public void setClvUsuario(String clvUsuario) {
        this.clvUsuario = clvUsuario;
    }

    public String getClvDispensador() {
        return clvDispensador;
    }

    public void setClvDispensador(String clvDispensador) {
        this.clvDispensador = clvDispensador;
    }

    public String getClvSesion() {
        return clvSesion;
    }

    public void setClvSesion(String clvSesion) {
        this.clvSesion = clvSesion;
    }

    public Double getLitrosSolicitados() {
        return litrosSolicitados;
    }

    public void setLitrosSolicitados(Double litrosSolicitados) {
        this.litrosSolicitados = litrosSolicitados;
    }

    public Double getLitrosReales() {
        return litrosReales;
    }

    public void setLitrosReales(Double litrosReales) {
        this.litrosReales = litrosReales;
    }

    public Integer getTiempoDispensacion() {
        return tiempoDispensacion;
    }

    public void setTiempoDispensacion(Integer tiempoDispensacion) {
        this.tiempoDispensacion = tiempoDispensacion;
    }

    public Integer getPulsosSensor() {
        return pulsosSensor;
    }

    public void setPulsosSensor(Integer pulsosSensor) {
        this.pulsosSensor = pulsosSensor;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

}

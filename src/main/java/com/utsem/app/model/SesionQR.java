package com.utsem.app.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "sesionqr")
public class SesionQR {

    @Id
    @Column(length = 10)
    private String clvSesion;

    @Column(length = 100, nullable = false, unique = true)
    private String tokenQR;

    @Column(nullable = false)
    private Double litros;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false)
    private LocalDateTime fechaExpiracion;

    @Column(length = 20, nullable = false)
    private String estado;

    @Column(length = 10, nullable = false)
    private String clvDispensador;

    @Column(length = 10, nullable = false)
    private String clvUsuario;

    public SesionQR() {
    }

    public String getClvSesion() {
        return clvSesion;
    }

    public void setClvSesion(String clvSesion) {
        this.clvSesion = clvSesion;
    }

    public String getTokenQR() {
        return tokenQR;
    }

    public void setTokenQR(String tokenQR) {
        this.tokenQR = tokenQR;
    }

    public Double getLitros() {
        return litros;
    }

    public void setLitros(Double litros) {
        this.litros = litros;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(LocalDateTime fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getClvDispensador() {
        return clvDispensador;
    }

    public void setClvDispensador(String clvDispensador) {
        this.clvDispensador = clvDispensador;
    }

    public String getClvUsuario() {
        return clvUsuario;
    }

    public void setClvUsuario(String clvUsuario) {
        this.clvUsuario = clvUsuario;
    }

}

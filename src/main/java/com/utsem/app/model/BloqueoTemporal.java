package com.utsem.app.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "bloqueo_temporal", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"clv_usuario"})
})
public class BloqueoTemporal {

    @Id
    @Column(length = 10)
    private String clvBloqueo;

    @Column(length = 10, nullable = false)
    private String clvUsuario;

    @Column(length = 10)
    private String clvAdmin;

    @Column(nullable = false)
    private LocalDateTime fechaInicio;

    @Column(nullable = false)
    private LocalDateTime fechaFin;

    @Column(length = 20, nullable = false)
    private String estado;

    @Column(length = 255)
    private String motivo;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    public BloqueoTemporal() {
    }

    public String getClvBloqueo() {
        return clvBloqueo;
    }

    public void setClvBloqueo(String clvBloqueo) {
        this.clvBloqueo = clvBloqueo;
    }

    public String getClvUsuario() {
        return clvUsuario;
    }

    public void setClvUsuario(String clvUsuario) {
        this.clvUsuario = clvUsuario;
    }

    public String getClvAdmin() {
        return clvAdmin;
    }

    public void setClvAdmin(String clvAdmin) {
        this.clvAdmin = clvAdmin;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDateTime fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDateTime fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public boolean isVigente() {
        return "VIGENTE".equalsIgnoreCase(estado) && 
               LocalDateTime.now().isBefore(fechaFin);
    }
}

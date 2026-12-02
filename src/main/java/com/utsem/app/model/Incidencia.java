package com.utsem.app.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "incidencia", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"clv_sesion_qr", "tipo_incidencia"})
})
public class Incidencia {

    @Id
    @Column(length = 10)
    private String clvIncidencia;

    @Column(length = 10, nullable = false)
    private String clvUsuario;

    @Column(length = 10)
    private String clvSesionQr;

    @Column(length = 50, nullable = false)
    private String tipoIncidencia;

    @Column(length = 255)
    private String descripcion;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(length = 20, nullable = false)
    private String estado;

    public Incidencia() {
    }

    public String getClvIncidencia() {
        return clvIncidencia;
    }

    public void setClvIncidencia(String clvIncidencia) {
        this.clvIncidencia = clvIncidencia;
    }

    public String getClvUsuario() {
        return clvUsuario;
    }

    public void setClvUsuario(String clvUsuario) {
        this.clvUsuario = clvUsuario;
    }

    public String getClvSesionQr() {
        return clvSesionQr;
    }

    public void setClvSesionQr(String clvSesionQr) {
        this.clvSesionQr = clvSesionQr;
    }

    public String getTipoIncidencia() {
        return tipoIncidencia;
    }

    public void setTipoIncidencia(String tipoIncidencia) {
        this.tipoIncidencia = tipoIncidencia;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}

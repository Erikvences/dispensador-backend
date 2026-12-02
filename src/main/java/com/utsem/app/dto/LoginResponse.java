package com.utsem.app.dto;

import java.time.LocalDateTime;

public class LoginResponse {

    private boolean success;
    private String mensaje;
    private String nombre;
    private String rol;
    
    private String clvUsuario;
    private String codigo;
    
    private boolean bloqueado;
    private LocalDateTime fechaFinBloqueo;
    private String motivo;
    private LocalDateTime fechaDisponibleVisitante;

    public LocalDateTime getFechaDisponibleVisitante() {
        return fechaDisponibleVisitante;
    }

    public void setFechaDisponibleVisitante(LocalDateTime fechaDisponibleVisitante) {
        this.fechaDisponibleVisitante = fechaDisponibleVisitante;
    }

    public String getClvUsuario() {
        return clvUsuario;
    }

    public void setClvUsuario(String clvUsuario) {
        this.clvUsuario = clvUsuario;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public LoginResponse() {
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    public LocalDateTime getFechaFinBloqueo() {
        return fechaFinBloqueo;
    }

    public void setFechaFinBloqueo(LocalDateTime fechaFinBloqueo) {
        this.fechaFinBloqueo = fechaFinBloqueo;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
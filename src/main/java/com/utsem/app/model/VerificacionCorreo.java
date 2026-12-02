package com.utsem.app.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "verificacion_correo")
public class VerificacionCorreo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nulo mientras el visitante aún no existe (registro pendiente).
    @Column(name = "clv_usuario", length = 10)
    private String clvUsuario;

    @Column(length = 150, nullable = false)
    private String correo;

    // Datos del registro pendiente; la cuenta solo se crea al confirmar el código.
    @Column(length = 100)
    private String nombreusu;

    @Column(length = 50)
    private String apepatusu;

    @Column(length = 50)
    private String apematusu;

    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getNombreusu() {
        return nombreusu;
    }

    public void setNombreusu(String nombreusu) {
        this.nombreusu = nombreusu;
    }

    public String getApepatusu() {
        return apepatusu;
    }

    public void setApepatusu(String apepatusu) {
        this.apepatusu = apepatusu;
    }

    public String getApematusu() {
        return apematusu;
    }

    public void setApematusu(String apematusu) {
        this.apematusu = apematusu;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public boolean esRegistroPendiente() {
        return passwordHash != null;
    }

    // Hash BCrypt del código; el código en texto plano nunca se almacena.
    @Column(name = "codigo_hash", length = 100, nullable = false)
    private String codigoHash;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_expiracion", nullable = false)
    private LocalDateTime fechaExpiracion;

    @Column(nullable = false)
    private int intentos = 0;

    // PENDIENTE, VERIFICADO, INVALIDADO
    @Column(length = 15, nullable = false)
    private String estado = "PENDIENTE";

    public Long getId() {
        return id;
    }

    public String getClvUsuario() {
        return clvUsuario;
    }

    public void setClvUsuario(String clvUsuario) {
        this.clvUsuario = clvUsuario;
    }

    public String getCodigoHash() {
        return codigoHash;
    }

    public void setCodigoHash(String codigoHash) {
        this.codigoHash = codigoHash;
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

    public int getIntentos() {
        return intentos;
    }

    public void setIntentos(int intentos) {
        this.intentos = intentos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}

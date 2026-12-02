package com.utsem.app.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @Column(length = 10)
    private String clvUsuario;

    @Column(length = 100, nullable = false)
    private String nombreusu;

    @Column(length = 50, nullable = false)
    private String apepatusu;

    @Column(length = 50, nullable = false)
    private String apematusu;

    @Column(length = 20, nullable = false, unique = true)
    private String matriculausu;

    @JsonIgnore
    @Column(length = 100, nullable = false)
    private String contrasenausu;

    @Column(length = 20, nullable = false)
    private String estadousu;

    @Column(length = 10, nullable = false)
    private String clvRol;
    
    @Column(length = 150, unique = true)
    private String correo;

    // Cuentas existentes quedan en 0 (no verificado) hasta que verifiquen su correo.
    @Column(name = "correo_verificado", nullable = false,
            columnDefinition = "TINYINT(1) NOT NULL DEFAULT 0")
    private boolean correoVerificado = false;

    public Usuario() {
    }

    public boolean isCorreoVerificado() {
        return correoVerificado;
    }

    public void setCorreoVerificado(boolean correoVerificado) {
        this.correoVerificado = correoVerificado;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
    
    public String getClvUsuario() {
        return clvUsuario;
    }

    public void setClvUsuario(String clvUsuario) {
        this.clvUsuario = clvUsuario;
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

    public String getMatriculausu() {
        return matriculausu;
    }

    public void setMatriculausu(String matriculausu) {
        this.matriculausu = matriculausu;
    }

    public String getContrasenausu() {
        return contrasenausu;
    }

    public void setContrasenausu(String contrasenausu) {
        this.contrasenausu = contrasenausu;
    }

    public String getEstadousu() {
        return estadousu;
    }

    public void setEstadousu(String estadousu) {
        this.estadousu = estadousu;
    }

    public String getClvRol() {
        return clvRol;
    }

    public void setClvRol(String clvRol) {
        this.clvRol = clvRol;
    }

}
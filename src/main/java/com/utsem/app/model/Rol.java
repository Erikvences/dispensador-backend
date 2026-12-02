package com.utsem.app.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rol")
public class Rol {

    @Id
    private String clvRol;

    private String nombreRol;

    public Rol() {
    }

    public String getClvRol() {
        return clvRol;
    }

    public void setClvRol(String clvRol) {
        this.clvRol = clvRol;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }
}
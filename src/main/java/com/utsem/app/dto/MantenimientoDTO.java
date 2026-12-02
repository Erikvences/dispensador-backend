package com.utsem.app.dto;

import java.time.LocalDateTime;

public class MantenimientoDTO {
    private Long id;
    private String tipo;
    private LocalDateTime fecha;
    private String componente;
    private String responsable;

    public MantenimientoDTO() {
    }

    public MantenimientoDTO(Long id, String tipo, LocalDateTime fecha, String componente, String responsable) {
        this.id = id;
        this.tipo = tipo;
        this.fecha = fecha;
        this.componente = componente;
        this.responsable = responsable;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getComponente() {
        return componente;
    }

    public void setComponente(String componente) {
        this.componente = componente;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }
}

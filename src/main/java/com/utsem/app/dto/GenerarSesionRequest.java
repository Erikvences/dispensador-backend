package com.utsem.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class GenerarSesionRequest {

    @NotBlank(message = "El usuario es obligatorio.")
    private String clvUsuario;

    @NotNull(message = "La cantidad de litros es obligatoria.")
    @Positive(message = "La cantidad de litros debe ser mayor a cero.")
    private Double litros;

    public GenerarSesionRequest() {
    }

    public String getClvUsuario() {
        return clvUsuario;
    }

    public void setClvUsuario(String clvUsuario) {
        this.clvUsuario = clvUsuario;
    }

    public Double getLitros() {
        return litros;
    }

    public void setLitros(Double litros) {
        this.litros = litros;
    }
}
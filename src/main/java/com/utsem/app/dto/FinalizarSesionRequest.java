package com.utsem.app.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Pattern;

public class FinalizarSesionRequest {

    @NotBlank(message = "El token QR es obligatorio.")
    private String tokenQR;

    @NotNull(message = "Los litros reales son obligatorios.")
    @PositiveOrZero(message = "Los litros reales no pueden ser negativos.")
    private Double litrosReales;

    @NotNull(message = "El tiempo de dispensación es obligatorio.")
    @PositiveOrZero(message = "El tiempo de dispensación no puede ser negativo.")
    private Integer tiempoDispensacion;

    @NotNull(message = "Los pulsos del sensor son obligatorios.")
    @PositiveOrZero(message = "Los pulsos del sensor no pueden ser negativos.")
    private Integer pulsosSensor;

    @JsonAlias("estado")
    @Pattern(regexp = "^(|ACTIVA|EN_PROCESO|EN_PAUSA|UTILIZADA|EXPIRADA|COMPLETADA|CANCELADA|FALLIDA|INTERRUPTIDA|ERROR)$", message = "Estado de proceso no válido.")
    private String estadoProceso;

    @Pattern(regexp = "^(|RETIRO_REPETIDO_BOTELLA)$", message = "Motivo de cancelación no válido.")
    private String motivo;

    public FinalizarSesionRequest() {
    }

    public String getTokenQR() {
        return tokenQR;
    }

    public void setTokenQR(String tokenQR) {
        this.tokenQR = tokenQR;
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

    public String getEstadoProceso() {
        return estadoProceso;
    }

    public void setEstadoProceso(String estadoProceso) {
        this.estadoProceso = estadoProceso;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}


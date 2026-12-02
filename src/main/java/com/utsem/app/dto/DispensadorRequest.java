package com.utsem.app.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class DispensadorRequest {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres.")
    private String nombre;

    @NotBlank(message = "La ubicación es obligatoria.")
    @Size(max = 150, message = "La ubicación no puede exceder 150 caracteres.")
    private String ubicacion;

    @NotNull(message = "La capacidad es obligatoria.")
    @DecimalMin(value = "0.1", message = "La capacidad debe ser mayor que 0.")
    @DecimalMax(value = "1000", message = "La capacidad no puede ser mayor a 1000 L.")
    private Double capacidadLitros;

    @NotBlank(message = "El estado es obligatorio.")
    @Pattern(regexp = "^(DISPONIBLE|MANTENIMIENTO|FUERA_SERVICIO)$", message = "Estado no permitido.")
    private String estado;

    public DispensadorRequest() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Double getCapacidadLitros() {
        return capacidadLitros;
    }

    public void setCapacidadLitros(Double capacidadLitros) {
        this.capacidadLitros = capacidadLitros;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

}

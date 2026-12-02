package com.utsem.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistroUsuarioRequest {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres.")
    @Pattern(regexp = "^[\\p{L} ]+$", message = "El nombre solo puede contener letras y espacios.")
    private String nombreusu;

    @NotBlank(message = "El apellido paterno es obligatorio.")
    @Size(min = 2, max = 50, message = "El apellido paterno debe tener entre 2 y 50 caracteres.")
    @Pattern(regexp = "^[\\p{L} ]+$", message = "El apellido paterno solo puede contener letras y espacios.")
    private String apepatusu;

    @Size(min = 0, max = 50, message = "El apellido materno no puede exceder 50 caracteres.")
    @Pattern(regexp = "^(|[\\p{L} ]+)$", message = "El apellido materno solo puede contener letras y espacios.")
    private String apematusu;

    @NotBlank(message = "La matrícula es obligatoria.")
    @Pattern(regexp = "^\\d{9}$", message = "La matrícula debe contener exactamente 9 dígitos.")
    private String matriculausu;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(min = 8, max = 30, message = "La contraseña debe tener entre 8 y 30 caracteres.")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$", message = "La contraseña debe incluir mayúscula, minúscula y número.")
    private String contrasenausu;

    public RegistroUsuarioRequest() {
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

}
package com.utsem.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CambiarPasswordRequest {

    @NotBlank(message = "El usuario es obligatorio.")
    private String clvUsuario;

    @NotBlank(message = "La contraseña actual es obligatoria.")
    private String passwordActual;

    @NotBlank(message = "La nueva contraseña es obligatoria.")
    @Size(min = 8, max = 30, message = "La nueva contraseña debe tener entre 8 y 30 caracteres.")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$", message = "La nueva contraseña debe incluir mayúscula, minúscula y número.")
    private String passwordNueva;

    @NotBlank(message = "La confirmación de la contraseña es obligatoria.")
    private String confirmarPassword;

	public String getClvUsuario() {
		return clvUsuario;
	}

	public void setClvUsuario(String clvUsuario) {
		this.clvUsuario = clvUsuario;
	}

	public String getPasswordActual() {
		return passwordActual;
	}

	public void setPasswordActual(String passwordActual) {
		this.passwordActual = passwordActual;
	}

	public String getPasswordNueva() {
		return passwordNueva;
	}

	public void setPasswordNueva(String passwordNueva) {
		this.passwordNueva = passwordNueva;
	}

	public String getConfirmarPassword() {
		return confirmarPassword;
	}

	public void setConfirmarPassword(String confirmarPassword) {
		this.confirmarPassword = confirmarPassword;
	}

    
}
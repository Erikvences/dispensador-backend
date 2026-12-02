
package com.utsem.app.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @NotBlank(message = "La matrícula o el correo electrónico son obligatorios.")
    private String matricula;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String password;

    public LoginRequest() {
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

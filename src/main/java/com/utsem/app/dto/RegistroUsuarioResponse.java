package com.utsem.app.dto;

import java.time.LocalDateTime;

public class RegistroUsuarioResponse {

    private boolean success;
    private String mensaje;
    private LocalDateTime timestamp = LocalDateTime.now();

    public RegistroUsuarioResponse() {
    }

    public RegistroUsuarioResponse(boolean success, String mensaje) {
        this.success = success;
        this.mensaje = mensaje;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getMessage() {
        return mensaje;
    }

    public void setMessage(String message) {
        this.mensaje = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}

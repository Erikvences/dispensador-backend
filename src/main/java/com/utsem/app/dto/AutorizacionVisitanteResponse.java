package com.utsem.app.dto;

public class AutorizacionVisitanteResponse {
    private boolean utilizada;
    private String mensaje;

    public AutorizacionVisitanteResponse(boolean utilizada) {
        this.utilizada = utilizada;
        this.mensaje = utilizada 
            ? "Ya completaste tu dispensación autorizada durante tu visita."
            : "Tienes disponible tu autorización para una dispensación.";
    }

    public boolean isUtilizada() {
        return utilizada;
    }

    public void setUtilizada(boolean utilizada) {
        this.utilizada = utilizada;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}

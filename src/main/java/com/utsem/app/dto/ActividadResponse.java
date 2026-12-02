package com.utsem.app.dto;

public class ActividadResponse {

    private String mensaje;

    private String fecha;

    private String tipo;

    public ActividadResponse() {
    }

    public ActividadResponse(String mensaje, String fecha, String tipo) {

        this.mensaje = mensaje;
        this.fecha = fecha;
        this.tipo = tipo;

    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

}
package com.utsem.app.dto;

import java.time.LocalDateTime;

import com.utsem.app.model.Notificacion;

public class NotificacionResponse {

    private Long id;
    private String tipo;
    private String mensaje;
    private boolean leida;
    private LocalDateTime fecha;

    public static NotificacionResponse from(Notificacion notificacion) {
        NotificacionResponse response = new NotificacionResponse();
        response.id = notificacion.getId();
        response.tipo = notificacion.getTipo();
        response.mensaje = notificacion.getMensaje();
        response.leida = notificacion.isLeida();
        response.fecha = notificacion.getFecha();
        return response;
    }

    public Long getId() { return id; }
    public String getTipo() { return tipo; }
    public String getMensaje() { return mensaje; }
    public boolean isLeida() { return leida; }
    public LocalDateTime getFecha() { return fecha; }
}

package com.utsem.app.dto;

import java.util.List;

public class NotificacionesResponse {

    private final List<NotificacionResponse> notificaciones;
    private final long pendientes;

    public NotificacionesResponse(List<NotificacionResponse> notificaciones, long pendientes) {
        this.notificaciones = notificaciones;
        this.pendientes = pendientes;
    }

    public List<NotificacionResponse> getNotificaciones() { return notificaciones; }
    public long getPendientes() { return pendientes; }
}

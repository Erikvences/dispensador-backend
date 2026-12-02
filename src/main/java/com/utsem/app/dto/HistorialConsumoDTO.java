package com.utsem.app.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public interface HistorialConsumoDTO {

    String getClvRegistro();

    String getNombreUsuario();

    String getMatriculaUsuario();

    String getTokenQR();

    Double getLitrosSolicitados();

    Double getLitrosReales();

    Integer getTiempoDispensacion();

    Integer getPulsosSensor();

    LocalDate getFecha();

    LocalTime getHora();

    String getEstado();

}
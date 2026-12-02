package com.utsem.app.dto;

public class ConsumoSemanalResponse {

    private String dia;

    private double litros;

    public ConsumoSemanalResponse() {
    }

    public ConsumoSemanalResponse(String dia, double litros) {

        this.dia = dia;
        this.litros = litros;

    }

    public String getDia() {
        return dia;
    }

    public void setDia(String dia) {
        this.dia = dia;
    }

    public double getLitros() {
        return litros;
    }

    public void setLitros(double litros) {
        this.litros = litros;
    }

}
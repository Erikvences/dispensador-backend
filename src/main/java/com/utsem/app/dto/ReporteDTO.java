
package com.utsem.app.dto;

import java.util.List;
import java.util.Map;

public class ReporteDTO {

    private Double litros;
    private Long llenados;
    private Long usuarios;
    private Double tiempoPromedio;
    private List<String> labels;
    private List<Double> datos;
    private Map<String, Long> estados;

    public Double getLitros() {
        return litros;
    }

    public void setLitros(Double litros) {
        this.litros = litros;
    }

    public Long getLlenados() {
        return llenados;
    }

    public void setLlenados(Long llenados) {
        this.llenados = llenados;
    }

    public Long getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(Long usuarios) {
        this.usuarios = usuarios;
    }

    public Double getTiempoPromedio() {
        return tiempoPromedio;
    }

    public void setTiempoPromedio(Double tiempoPromedio) {
        this.tiempoPromedio = tiempoPromedio;
    }

    public List<String> getLabels() {
        return labels;
    }

    public void setLabels(List<String> labels) {
        this.labels = labels;
    }

    public List<Double> getDatos() {
        return datos;
    }

    public void setDatos(List<Double> datos) {
        this.datos = datos;
    }

    public Map<String, Long> getEstados() {
        return estados;
    }

    public void setEstados(Map<String, Long> estados) {
        this.estados = estados;
    }
}

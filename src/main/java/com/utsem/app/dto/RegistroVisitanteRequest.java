
package com.utsem.app.dto;

public class RegistroVisitanteRequest {

    private String nombreusu;
    private String apepatusu;
    private String apematusu;
    private String correo;
    private String contrasenausu;

    public String getNombreusu() {
        return nombreusu;
    }

    public void setNombreusu(String nombreusu) {
        this.nombreusu = nombreusu;
    }

    public String getApepatusu() {
        return apepatusu;
    }

    public void setApepatusu(String apepatusu) {
        this.apepatusu = apepatusu;
    }

    public String getApematusu() {
        return apematusu;
    }

    public void setApematusu(String apematusu) {
        this.apematusu = apematusu;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasenausu() {
        return contrasenausu;
    }

    public void setContrasenausu(String contrasenausu) {
        this.contrasenausu = contrasenausu;
    }
}

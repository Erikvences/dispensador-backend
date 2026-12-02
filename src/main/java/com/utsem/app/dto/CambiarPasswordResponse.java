package com.utsem.app.dto;

public class CambiarPasswordResponse {

    private boolean success;

    private String mensaje;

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

    

}
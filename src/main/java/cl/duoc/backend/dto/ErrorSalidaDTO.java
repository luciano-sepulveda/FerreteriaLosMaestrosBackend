package cl.duoc.backend.dto;

import java.util.ArrayList;
import java.util.List;

public class ErrorSalidaDTO {

	private String mensaje;
	private List<String> detalles = new ArrayList<>();

	public ErrorSalidaDTO() {
	}

	public ErrorSalidaDTO(String mensaje, List<String> detalles) {
		this.mensaje = mensaje;
		this.detalles = detalles;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}

	public List<String> getDetalles() {
		return detalles;
	}

	public void setDetalles(List<String> detalles) {
		this.detalles = detalles;
	}
}

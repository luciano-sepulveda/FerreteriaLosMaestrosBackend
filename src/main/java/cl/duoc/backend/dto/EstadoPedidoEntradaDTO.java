package cl.duoc.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EstadoPedidoEntradaDTO {

	@Schema(description = "Nuevo estado del pedido", example = "EN_PREPARACION")
	@NotBlank(message = "El estado es obligatorio")
	@Size(max = 30, message = "El estado no puede superar 30 caracteres")
	private String estado;

	public EstadoPedidoEntradaDTO() {
	}

	public EstadoPedidoEntradaDTO(String estado) {
		this.estado = estado;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}
}

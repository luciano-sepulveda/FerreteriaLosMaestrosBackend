package cl.duoc.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class PedidoEntradaDTO {

	@Schema(description = "Dirección de entrega del pedido", example = "Av. Ejemplo 123, Santiago")
	@NotBlank(message = "La dirección de entrega es obligatoria")
	@Size(max = 200, message = "La dirección de entrega no puede superar 200 caracteres")
	private String direccionEntrega;

	@Schema(description = "Productos y cantidades incluidas en el pedido",
			example = "[{\"productoId\": 1, \"cantidad\": 2}]")
	@NotEmpty(message = "El pedido debe incluir al menos un detalle")
	@Valid
	private List<DetallePedidoEntradaDTO> detalles;

	public PedidoEntradaDTO() {
	}

	public PedidoEntradaDTO(String direccionEntrega, List<DetallePedidoEntradaDTO> detalles) {
		this.direccionEntrega = direccionEntrega;
		this.detalles = detalles;
	}

	public String getDireccionEntrega() {
		return direccionEntrega;
	}

	public void setDireccionEntrega(String direccionEntrega) {
		this.direccionEntrega = direccionEntrega;
	}

	public List<DetallePedidoEntradaDTO> getDetalles() {
		return detalles;
	}

	public void setDetalles(List<DetallePedidoEntradaDTO> detalles) {
		this.detalles = detalles;
	}
}

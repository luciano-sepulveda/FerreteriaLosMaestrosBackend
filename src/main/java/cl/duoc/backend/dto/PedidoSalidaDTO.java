package cl.duoc.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PedidoSalidaDTO {

	private Long id;
	private Long usuarioId;
	private LocalDateTime fechaCreacion;
	private String estado;
	private BigDecimal total;
	private String direccionEntrega;
	private List<DetallePedidoSalidaDTO> detalles = new ArrayList<>();

	public PedidoSalidaDTO() {
	}

	public PedidoSalidaDTO(Long id, Long usuarioId, LocalDateTime fechaCreacion, String estado, BigDecimal total,
			String direccionEntrega, List<DetallePedidoSalidaDTO> detalles) {
		this.id = id;
		this.usuarioId = usuarioId;
		this.fechaCreacion = fechaCreacion;
		this.estado = estado;
		this.total = total;
		this.direccionEntrega = direccionEntrega;
		this.detalles = detalles;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

	public void setUsuarioId(Long usuarioId) {
		this.usuarioId = usuarioId;
	}

	public LocalDateTime getFechaCreacion() {
		return fechaCreacion;
	}

	public void setFechaCreacion(LocalDateTime fechaCreacion) {
		this.fechaCreacion = fechaCreacion;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public BigDecimal getTotal() {
		return total;
	}

	public void setTotal(BigDecimal total) {
		this.total = total;
	}

	public String getDireccionEntrega() {
		return direccionEntrega;
	}

	public void setDireccionEntrega(String direccionEntrega) {
		this.direccionEntrega = direccionEntrega;
	}

	public List<DetallePedidoSalidaDTO> getDetalles() {
		return detalles;
	}

	public void setDetalles(List<DetallePedidoSalidaDTO> detalles) {
		this.detalles = detalles;
	}
}

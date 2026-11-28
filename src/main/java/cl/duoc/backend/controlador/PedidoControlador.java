package cl.duoc.backend.controlador;

import cl.duoc.backend.dto.EstadoPedidoEntradaDTO;
import cl.duoc.backend.dto.PedidoEntradaDTO;
import cl.duoc.backend.dto.PedidoSalidaDTO;
import cl.duoc.backend.servicio.PedidoServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoControlador {

	private final PedidoServicio pedidoServicio;

	public PedidoControlador(PedidoServicio pedidoServicio) {
		this.pedidoServicio = pedidoServicio;
	}

	@PostMapping
	public ResponseEntity<PedidoSalidaDTO> crear(
			@Valid @RequestBody PedidoEntradaDTO entrada,
			Authentication autenticacion) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(pedidoServicio.crear(entrada, autenticacion.getName()));
	}

	@GetMapping
	public ResponseEntity<List<PedidoSalidaDTO>> listar(Authentication autenticacion) {
		return ResponseEntity.ok(pedidoServicio.listar(autenticacion));
	}

	@GetMapping("/{id}")
	public ResponseEntity<PedidoSalidaDTO> obtener(
			@PathVariable Long id,
			Authentication autenticacion) {
		return ResponseEntity.ok(pedidoServicio.obtener(id, autenticacion));
	}

	@PatchMapping("/{id}/estado")
	@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
	public ResponseEntity<PedidoSalidaDTO> actualizarEstado(
			@PathVariable Long id,
			@Valid @RequestBody EstadoPedidoEntradaDTO entrada) {
		return ResponseEntity.ok(pedidoServicio.actualizarEstado(id, entrada.getEstado()));
	}
}

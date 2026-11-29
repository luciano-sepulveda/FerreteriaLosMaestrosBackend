package cl.duoc.backend.controlador;

import cl.duoc.backend.dto.EstadoPedidoEntradaDTO;
import cl.duoc.backend.dto.PedidoEntradaDTO;
import cl.duoc.backend.dto.PedidoSalidaDTO;
import cl.duoc.backend.servicio.PedidoServicio;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Pedidos", description = "Creación, consulta y actualización de pedidos")
public class PedidoControlador {

	private final PedidoServicio pedidoServicio;

	public PedidoControlador(PedidoServicio pedidoServicio) {
		this.pedidoServicio = pedidoServicio;
	}

	@PostMapping
	@Operation(summary = "Crear pedido", description = "Crea un pedido para la cuenta autenticada y descuenta el stock.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Pedido creado"),
			@ApiResponse(responseCode = "400", description = "Los datos enviados no son válidos"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "404", description = "No se encontró el usuario o uno de los productos"),
			@ApiResponse(responseCode = "409", description = "Producto no disponible o stock insuficiente")
	})
	public ResponseEntity<PedidoSalidaDTO> crear(
			@Valid @RequestBody PedidoEntradaDTO entrada,
			Authentication autenticacion) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(pedidoServicio.crear(entrada, autenticacion.getName()));
	}

	@GetMapping
	@Operation(summary = "Listar pedidos", description = "Administradores y vendedores ven todos los pedidos; clientes solo los propios.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Pedidos obtenidos"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "404", description = "No se encontró la cuenta autenticada")
	})
	public ResponseEntity<List<PedidoSalidaDTO>> listar(Authentication autenticacion) {
		return ResponseEntity.ok(pedidoServicio.listar(autenticacion));
	}

	@GetMapping("/{id}")
	@Operation(summary = "Consultar pedido", description = "Devuelve un pedido propio o cualquier pedido para administradores y vendedores.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Pedido obtenido"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "403", description = "No tienes permiso para consultar este pedido"),
			@ApiResponse(responseCode = "404", description = "No se encontró el pedido")
	})
	public ResponseEntity<PedidoSalidaDTO> obtener(
			@PathVariable Long id,
			Authentication autenticacion) {
		return ResponseEntity.ok(pedidoServicio.obtener(id, autenticacion));
	}

	@PatchMapping("/{id}/estado")
	@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
	@Operation(summary = "Actualizar estado del pedido", description = "Actualiza el estado de un pedido. Al cancelarlo se repone el stock.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Estado actualizado"),
			@ApiResponse(responseCode = "400", description = "Los datos enviados no son válidos"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "403", description = "Se requiere rol de administrador o vendedor"),
			@ApiResponse(responseCode = "404", description = "No se encontró el pedido o uno de sus productos"),
			@ApiResponse(responseCode = "409", description = "Estado no permitido para el pedido")
	})
	public ResponseEntity<PedidoSalidaDTO> actualizarEstado(
			@PathVariable Long id,
			@Valid @RequestBody EstadoPedidoEntradaDTO entrada) {
		return ResponseEntity.ok(pedidoServicio.actualizarEstado(id, entrada.getEstado()));
	}
}

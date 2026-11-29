package cl.duoc.backend.controlador;

import cl.duoc.backend.dto.ProductoEntradaDTO;
import cl.duoc.backend.dto.ProductoSalidaDTO;
import cl.duoc.backend.servicio.ProductoServicio;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Consulta y administración del catálogo")
public class ProductoControlador {

	private final ProductoServicio productoServicio;

	public ProductoControlador(ProductoServicio productoServicio) {
		this.productoServicio = productoServicio;
	}

	@GetMapping
	@Operation(summary = "Listar productos", description = "Devuelve los productos activos del catálogo.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Productos obtenidos")
	})
	@SecurityRequirements
	public ResponseEntity<List<ProductoSalidaDTO>> listar() {
		return ResponseEntity.ok(productoServicio.listarActivos());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Consultar producto", description = "Devuelve un producto activo por su identificador.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Producto obtenido"),
			@ApiResponse(responseCode = "404", description = "No se encontró el producto activo")
	})
	@SecurityRequirements
	public ResponseEntity<ProductoSalidaDTO> obtener(@PathVariable Long id) {
		return ResponseEntity.ok(productoServicio.obtenerActivo(id));
	}

	@PostMapping
	@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
	@Operation(summary = "Crear producto", description = "Agrega un producto al catálogo.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Producto creado"),
			@ApiResponse(responseCode = "400", description = "Los datos enviados no son válidos"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "403", description = "Se requiere rol de administrador o vendedor")
	})
	public ResponseEntity<ProductoSalidaDTO> crear(@Valid @RequestBody ProductoEntradaDTO entrada) {
		return ResponseEntity.status(HttpStatus.CREATED).body(productoServicio.crear(entrada));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
	@Operation(summary = "Actualizar producto", description = "Actualiza los datos de un producto activo.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Producto actualizado"),
			@ApiResponse(responseCode = "400", description = "Los datos enviados no son válidos"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "403", description = "Se requiere rol de administrador o vendedor"),
			@ApiResponse(responseCode = "404", description = "No se encontró el producto activo")
	})
	public ResponseEntity<ProductoSalidaDTO> actualizar(
			@PathVariable Long id,
			@Valid @RequestBody ProductoEntradaDTO entrada) {
		return ResponseEntity.ok(productoServicio.actualizar(id, entrada));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Operation(summary = "Desactivar producto", description = "Desactiva un producto sin eliminar su registro.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Producto desactivado"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "403", description = "Se requiere rol de administrador"),
			@ApiResponse(responseCode = "404", description = "No se encontró el producto")
	})
	public ResponseEntity<Void> desactivar(@PathVariable Long id) {
		productoServicio.desactivar(id);
		return ResponseEntity.noContent().build();
	}
}

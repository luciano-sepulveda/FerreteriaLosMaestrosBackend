package cl.duoc.backend.controlador;

import cl.duoc.backend.dto.ProductoEntradaDTO;
import cl.duoc.backend.dto.ProductoSalidaDTO;
import cl.duoc.backend.servicio.ProductoServicio;
import jakarta.validation.Valid;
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
public class ProductoControlador {

	private final ProductoServicio productoServicio;

	public ProductoControlador(ProductoServicio productoServicio) {
		this.productoServicio = productoServicio;
	}

	@GetMapping
	public ResponseEntity<List<ProductoSalidaDTO>> listar() {
		return ResponseEntity.ok(productoServicio.listarActivos());
	}

	@GetMapping("/{id}")
	public ResponseEntity<ProductoSalidaDTO> obtener(@PathVariable Long id) {
		return ResponseEntity.ok(productoServicio.obtenerActivo(id));
	}

	@PostMapping
	@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
	public ResponseEntity<ProductoSalidaDTO> crear(@Valid @RequestBody ProductoEntradaDTO entrada) {
		return ResponseEntity.status(HttpStatus.CREATED).body(productoServicio.crear(entrada));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
	public ResponseEntity<ProductoSalidaDTO> actualizar(
			@PathVariable Long id,
			@Valid @RequestBody ProductoEntradaDTO entrada) {
		return ResponseEntity.ok(productoServicio.actualizar(id, entrada));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<Void> desactivar(@PathVariable Long id) {
		productoServicio.desactivar(id);
		return ResponseEntity.noContent().build();
	}
}

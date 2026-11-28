package cl.duoc.backend.controlador;

import cl.duoc.backend.dto.UsuarioEntradaDTO;
import cl.duoc.backend.dto.UsuarioSalidaDTO;
import cl.duoc.backend.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/api/v1/usuarios")
public class UsuarioControlador {

	private final UsuarioServicio usuarioServicio;

	public UsuarioControlador(UsuarioServicio usuarioServicio) {
		this.usuarioServicio = usuarioServicio;
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<List<UsuarioSalidaDTO>> listar() {
		return ResponseEntity.ok(usuarioServicio.listar());
	}

	@GetMapping("/{id}")
	public ResponseEntity<UsuarioSalidaDTO> obtener(@PathVariable Long id, Authentication autenticacion) {
		return ResponseEntity.ok(usuarioServicio.obtener(id, autenticacion));
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<UsuarioSalidaDTO> crear(@Valid @RequestBody UsuarioEntradaDTO entrada) {
		return ResponseEntity.status(HttpStatus.CREATED).body(usuarioServicio.crear(entrada));
	}

	@PutMapping("/{id}")
	public ResponseEntity<UsuarioSalidaDTO> actualizar(
			@PathVariable Long id,
			@Valid @RequestBody UsuarioEntradaDTO entrada,
			Authentication autenticacion) {
		return ResponseEntity.ok(usuarioServicio.actualizar(id, entrada, autenticacion));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<Void> desactivar(@PathVariable Long id) {
		usuarioServicio.desactivar(id);
		return ResponseEntity.noContent().build();
	}
}

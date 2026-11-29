package cl.duoc.backend.controlador;

import cl.duoc.backend.dto.UsuarioEntradaDTO;
import cl.duoc.backend.dto.UsuarioSalidaDTO;
import cl.duoc.backend.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Usuarios", description = "Consulta y administración de cuentas")
public class UsuarioControlador {

	private final UsuarioServicio usuarioServicio;

	public UsuarioControlador(UsuarioServicio usuarioServicio) {
		this.usuarioServicio = usuarioServicio;
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Operation(summary = "Listar usuarios", description = "Devuelve todas las cuentas. Disponible para administradores.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Usuarios obtenidos"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "403", description = "Se requiere rol de administrador")
	})
	public ResponseEntity<List<UsuarioSalidaDTO>> listar() {
		return ResponseEntity.ok(usuarioServicio.listar());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Consultar usuario", description = "Devuelve una cuenta propia o cualquier cuenta si es administrador.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Usuario obtenido"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "403", description = "No tienes permiso para consultar esta cuenta"),
			@ApiResponse(responseCode = "404", description = "No se encontró el usuario")
	})
	public ResponseEntity<UsuarioSalidaDTO> obtener(@PathVariable Long id, Authentication autenticacion) {
		return ResponseEntity.ok(usuarioServicio.obtener(id, autenticacion));
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Operation(summary = "Crear usuario", description = "Crea una cuenta. Disponible para administradores.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Usuario creado"),
			@ApiResponse(responseCode = "400", description = "Los datos enviados no son válidos"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "403", description = "Se requiere rol de administrador"),
			@ApiResponse(responseCode = "404", description = "No se encontró el rol solicitado"),
			@ApiResponse(responseCode = "409", description = "El correo ya está registrado o falta un dato de creación")
	})
	public ResponseEntity<UsuarioSalidaDTO> crear(@Valid @RequestBody UsuarioEntradaDTO entrada) {
		return ResponseEntity.status(HttpStatus.CREATED).body(usuarioServicio.crear(entrada));
	}

	@PutMapping("/{id}")
	@Operation(summary = "Actualizar usuario", description = "Actualiza una cuenta propia o cualquier cuenta si es administrador.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Usuario actualizado"),
			@ApiResponse(responseCode = "400", description = "Los datos enviados no son válidos"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "403", description = "No tienes permiso para modificar esta cuenta"),
			@ApiResponse(responseCode = "404", description = "No se encontró el usuario o rol"),
			@ApiResponse(responseCode = "409", description = "El correo ya está registrado")
	})
	public ResponseEntity<UsuarioSalidaDTO> actualizar(
			@PathVariable Long id,
			@Valid @RequestBody UsuarioEntradaDTO entrada,
			Authentication autenticacion) {
		return ResponseEntity.ok(usuarioServicio.actualizar(id, entrada, autenticacion));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Operation(summary = "Desactivar usuario", description = "Desactiva una cuenta sin eliminar su registro.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Usuario desactivado"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "403", description = "Se requiere rol de administrador"),
			@ApiResponse(responseCode = "404", description = "No se encontró el usuario")
	})
	public ResponseEntity<Void> desactivar(@PathVariable Long id) {
		usuarioServicio.desactivar(id);
		return ResponseEntity.noContent().build();
	}
}

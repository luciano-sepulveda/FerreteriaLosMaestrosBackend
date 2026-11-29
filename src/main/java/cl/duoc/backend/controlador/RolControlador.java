package cl.duoc.backend.controlador;

import cl.duoc.backend.dto.RolSalidaDTO;
import cl.duoc.backend.repositorio.RolRepositorio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/roles")
@Tag(name = "Roles", description = "Consulta de roles disponibles")
public class RolControlador {

	private final RolRepositorio rolRepositorio;

	public RolControlador(RolRepositorio rolRepositorio) {
		this.rolRepositorio = rolRepositorio;
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@Operation(summary = "Listar roles", description = "Devuelve todos los roles. Disponible para administradores.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Roles obtenidos"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "403", description = "Se requiere rol de administrador")
	})
	public ResponseEntity<List<RolSalidaDTO>> listar() {
		List<RolSalidaDTO> roles = rolRepositorio.findAll().stream()
				.map(rol -> new RolSalidaDTO(rol.getId(), rol.getNombre()))
				.toList();
		return ResponseEntity.ok(roles);
	}
}

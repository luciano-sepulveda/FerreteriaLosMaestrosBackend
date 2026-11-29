package cl.duoc.backend.controlador;

import cl.duoc.backend.dto.RolSalidaDTO;
import cl.duoc.backend.repositorio.RolRepositorio;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/roles")
public class RolControlador {

	private final RolRepositorio rolRepositorio;

	public RolControlador(RolRepositorio rolRepositorio) {
		this.rolRepositorio = rolRepositorio;
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<List<RolSalidaDTO>> listar() {
		List<RolSalidaDTO> roles = rolRepositorio.findAll().stream()
				.map(rol -> new RolSalidaDTO(rol.getId(), rol.getNombre()))
				.toList();
		return ResponseEntity.ok(roles);
	}
}

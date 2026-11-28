package cl.duoc.backend.controlador;

import cl.duoc.backend.dto.LoginEntradaDTO;
import cl.duoc.backend.dto.RegistroEntradaDTO;
import cl.duoc.backend.dto.TokenSalidaDTO;
import cl.duoc.backend.dto.UsuarioSalidaDTO;
import cl.duoc.backend.servicio.AutenticacionServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AutenticacionControlador {

	private final AutenticacionServicio autenticacionServicio;

	public AutenticacionControlador(AutenticacionServicio autenticacionServicio) {
		this.autenticacionServicio = autenticacionServicio;
	}

	@PostMapping("/registro")
	public ResponseEntity<TokenSalidaDTO> registrar(@Valid @RequestBody RegistroEntradaDTO entrada) {
		return ResponseEntity.status(HttpStatus.CREATED).body(autenticacionServicio.registrar(entrada));
	}

	@PostMapping("/login")
	public ResponseEntity<TokenSalidaDTO> iniciarSesion(@Valid @RequestBody LoginEntradaDTO entrada) {
		return ResponseEntity.ok(autenticacionServicio.iniciarSesion(entrada));
	}

	@GetMapping("/perfil")
	public ResponseEntity<UsuarioSalidaDTO> obtenerPerfil(Authentication autenticacion) {
		return ResponseEntity.ok(autenticacionServicio.obtenerPerfil(autenticacion.getName()));
	}
}

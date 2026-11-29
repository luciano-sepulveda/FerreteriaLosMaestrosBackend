package cl.duoc.backend.controlador;

import cl.duoc.backend.dto.LoginEntradaDTO;
import cl.duoc.backend.dto.RegistroEntradaDTO;
import cl.duoc.backend.dto.TokenSalidaDTO;
import cl.duoc.backend.dto.UsuarioSalidaDTO;
import cl.duoc.backend.servicio.AutenticacionServicio;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y consulta del perfil")
public class AutenticacionControlador {

	private final AutenticacionServicio autenticacionServicio;

	public AutenticacionControlador(AutenticacionServicio autenticacionServicio) {
		this.autenticacionServicio = autenticacionServicio;
	}

	@PostMapping("/registro")
	@Operation(summary = "Registrar una cuenta", description = "Registra una cuenta de cliente y devuelve su token.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Cuenta registrada"),
			@ApiResponse(responseCode = "400", description = "Los datos enviados no son válidos"),
			@ApiResponse(responseCode = "404", description = "No está disponible el rol de cliente"),
			@ApiResponse(responseCode = "409", description = "Ya existe una cuenta con ese correo")
	})
	@SecurityRequirements
	public ResponseEntity<TokenSalidaDTO> registrar(@Valid @RequestBody RegistroEntradaDTO entrada) {
		return ResponseEntity.status(HttpStatus.CREATED).body(autenticacionServicio.registrar(entrada));
	}

	@PostMapping("/login")
	@Operation(summary = "Iniciar sesión", description = "Valida las credenciales y devuelve un token JWT.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Credenciales válidas"),
			@ApiResponse(responseCode = "400", description = "Los datos enviados no son válidos"),
			@ApiResponse(responseCode = "401", description = "Correo o clave inválidos")
	})
	@SecurityRequirements
	public ResponseEntity<TokenSalidaDTO> iniciarSesion(@Valid @RequestBody LoginEntradaDTO entrada) {
		return ResponseEntity.ok(autenticacionServicio.iniciarSesion(entrada));
	}

	@GetMapping("/perfil")
	@Operation(summary = "Consultar perfil", description = "Devuelve los datos de la cuenta autenticada.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Perfil obtenido"),
			@ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
			@ApiResponse(responseCode = "404", description = "No se encontró la cuenta")
	})
	public ResponseEntity<UsuarioSalidaDTO> obtenerPerfil(Authentication autenticacion) {
		return ResponseEntity.ok(autenticacionServicio.obtenerPerfil(autenticacion.getName()));
	}
}

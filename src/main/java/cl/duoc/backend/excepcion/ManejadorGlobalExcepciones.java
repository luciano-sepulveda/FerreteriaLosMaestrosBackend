package cl.duoc.backend.excepcion;

import cl.duoc.backend.dto.ErrorSalidaDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class ManejadorGlobalExcepciones {

	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ResponseEntity<ErrorSalidaDTO> manejarRecursoNoEncontrado(RecursoNoEncontradoException excepcion) {
		return responder(HttpStatus.NOT_FOUND, excepcion.getMessage(), List.of());
	}

	@ExceptionHandler(ConflictoNegocioException.class)
	public ResponseEntity<ErrorSalidaDTO> manejarConflictoNegocio(ConflictoNegocioException excepcion) {
		return responder(HttpStatus.CONFLICT, excepcion.getMessage(), List.of());
	}

	@ExceptionHandler({AccesoDenegadoException.class, AccessDeniedException.class})
	public ResponseEntity<ErrorSalidaDTO> manejarAccesoDenegado(RuntimeException excepcion) {
		return responder(HttpStatus.FORBIDDEN, excepcion.getMessage(), List.of());
	}

	@ExceptionHandler(CredencialesInvalidasException.class)
	public ResponseEntity<ErrorSalidaDTO> manejarCredencialesInvalidas(CredencialesInvalidasException excepcion) {
		return responder(HttpStatus.UNAUTHORIZED, excepcion.getMessage(), List.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorSalidaDTO> manejarValidacionCuerpo(MethodArgumentNotValidException excepcion) {
		List<String> detalles = excepcion.getBindingResult().getFieldErrors().stream()
				.map(this::detalleCampo)
				.toList();
		return responder(HttpStatus.BAD_REQUEST, "Los datos enviados no son válidos", detalles);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ErrorSalidaDTO> manejarValidacionParametro(ConstraintViolationException excepcion) {
		List<String> detalles = excepcion.getConstraintViolations().stream()
				.map(this::detalleViolacion)
				.toList();
		return responder(HttpStatus.BAD_REQUEST, "Los datos enviados no son válidos", detalles);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorSalidaDTO> manejarCuerpoIlegible(HttpMessageNotReadableException excepcion) {
		return responder(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es válido", List.of());
	}

	private String detalleCampo(FieldError error) {
		return error.getField() + ": " + error.getDefaultMessage();
	}

	private String detalleViolacion(ConstraintViolation<?> violacion) {
		return violacion.getPropertyPath() + ": " + violacion.getMessage();
	}

	private ResponseEntity<ErrorSalidaDTO> responder(HttpStatus estado, String mensaje, List<String> detalles) {
		return ResponseEntity.status(estado).body(new ErrorSalidaDTO(mensaje, detalles));
	}
}

package cl.duoc.backend.excepcion;

public class ConflictoNegocioException extends RuntimeException {

	public ConflictoNegocioException(String mensaje) {
		super(mensaje);
	}
}

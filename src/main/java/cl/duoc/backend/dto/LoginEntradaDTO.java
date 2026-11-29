package cl.duoc.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginEntradaDTO {

	@Schema(description = "Correo registrado de la cuenta", example = "cliente@ejemplo.cl")
	@NotBlank(message = "El correo es obligatorio")
	@Email(message = "El correo no tiene un formato válido")
	@Size(max = 120, message = "El correo no puede superar 120 caracteres")
	private String correo;

	@Schema(description = "Clave asociada a la cuenta", example = "ClaveFicticia123!")
	@NotBlank(message = "La clave es obligatoria")
	@Size(min = 8, max = 72, message = "La clave debe tener entre 8 y 72 caracteres")
	private String clave;

	public LoginEntradaDTO() {
	}

	public LoginEntradaDTO(String correo, String clave) {
		this.correo = correo;
		this.clave = clave;
	}

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public String getClave() {
		return clave;
	}

	public void setClave(String clave) {
		this.clave = clave;
	}
}

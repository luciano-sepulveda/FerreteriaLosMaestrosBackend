package cl.duoc.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UsuarioEntradaDTO {

	@Schema(description = "Nombre de la persona", example = "Ana Ejemplo")
	@NotBlank(message = "El nombre es obligatorio")
	@Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
	private String nombre;

	@Schema(description = "Correo de la cuenta", example = "ana.ejemplo@correo.cl")
	@NotBlank(message = "El correo es obligatorio")
	@Email(message = "El correo no tiene un formato válido")
	@Size(max = 120, message = "El correo no puede superar 120 caracteres")
	private String correo;

	@Schema(description = "Clave requerida al crear; opcional al actualizar", example = "ClaveFicticia123!")
	@Size(min = 8, max = 72, message = "La clave debe tener entre 8 y 72 caracteres")
	private String clave;

	@Schema(description = "Identificador del rol asignado", example = "2")
	private Long rolId;

	@Schema(description = "Indica si la cuenta está activa", example = "true")
	private Boolean activo;

	public UsuarioEntradaDTO() {
	}

	public UsuarioEntradaDTO(String nombre, String correo, String clave, Long rolId, Boolean activo) {
		this.nombre = nombre;
		this.correo = correo;
		this.clave = clave;
		this.rolId = rolId;
		this.activo = activo;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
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

	public Long getRolId() {
		return rolId;
	}

	public void setRolId(Long rolId) {
		this.rolId = rolId;
	}

	public Boolean getActivo() {
		return activo;
	}

	public void setActivo(Boolean activo) {
		this.activo = activo;
	}
}

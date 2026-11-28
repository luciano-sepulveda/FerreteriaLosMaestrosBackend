package cl.duoc.backend.dto;

public class TokenSalidaDTO {

	private String tokenAcceso;
	private String tipoToken;
	private Long expiracionMs;
	private UsuarioSalidaDTO usuario;

	public TokenSalidaDTO() {
	}

	public TokenSalidaDTO(String tokenAcceso, String tipoToken, Long expiracionMs, UsuarioSalidaDTO usuario) {
		this.tokenAcceso = tokenAcceso;
		this.tipoToken = tipoToken;
		this.expiracionMs = expiracionMs;
		this.usuario = usuario;
	}

	public String getTokenAcceso() {
		return tokenAcceso;
	}

	public void setTokenAcceso(String tokenAcceso) {
		this.tokenAcceso = tokenAcceso;
	}

	public String getTipoToken() {
		return tipoToken;
	}

	public void setTipoToken(String tipoToken) {
		this.tipoToken = tipoToken;
	}

	public Long getExpiracionMs() {
		return expiracionMs;
	}

	public void setExpiracionMs(Long expiracionMs) {
		this.expiracionMs = expiracionMs;
	}

	public UsuarioSalidaDTO getUsuario() {
		return usuario;
	}

	public void setUsuario(UsuarioSalidaDTO usuario) {
		this.usuario = usuario;
	}
}

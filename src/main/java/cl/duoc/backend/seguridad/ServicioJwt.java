package cl.duoc.backend.seguridad;

import cl.duoc.backend.modelo.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class ServicioJwt {

	private final SecretKey clave;
	private final String emisor;
	private final String destinatario;
	private final long expiracionMs;

	public ServicioJwt(
			@Value("${jwt.secreto}") String secreto,
			@Value("${jwt.emisor}") String emisor,
			@Value("${jwt.destinatario}") String destinatario,
			@Value("${jwt.expiracion-ms}") long expiracionMs) {
		this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
		this.emisor = emisor;
		this.destinatario = destinatario;
		this.expiracionMs = expiracionMs;
	}

	public String crearToken(Usuario usuario) {
		Date ahora = new Date();
		return Jwts.builder()
				.subject(usuario.getCorreo())
				.issuer(emisor)
				.audience().add(destinatario).and()
				.issuedAt(ahora)
				.expiration(new Date(ahora.getTime() + expiracionMs))
				.claim("usuarioId", usuario.getId())
				.claim("rol", usuario.getRol().getNombre())
				.signWith(clave, Jwts.SIG.HS256)
				.compact();
	}

	public Claims validarYObtenerReclamos(String token) {
		Jws<Claims> reclamosFirmados = Jwts.parser()
				.verifyWith(clave)
				.requireIssuer(emisor)
				.requireAudience(destinatario)
				.build()
				.parseSignedClaims(token);
		Claims reclamos = reclamosFirmados.getPayload();
		Object identificadorUsuario = reclamos.get("usuarioId");
		if (reclamos.getSubject() == null || reclamos.getSubject().isBlank()
				|| !(identificadorUsuario instanceof Number)
				|| reclamos.get("rol", String.class) == null) {
			throw new IllegalArgumentException("El token no contiene los datos de usuario requeridos");
		}
		return reclamos;
	}

	public long getExpiracionMs() {
		return expiracionMs;
	}
}

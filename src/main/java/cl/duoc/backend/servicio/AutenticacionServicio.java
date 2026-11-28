package cl.duoc.backend.servicio;

import cl.duoc.backend.dto.LoginEntradaDTO;
import cl.duoc.backend.dto.RegistroEntradaDTO;
import cl.duoc.backend.dto.TokenSalidaDTO;
import cl.duoc.backend.dto.UsuarioSalidaDTO;
import cl.duoc.backend.excepcion.ConflictoNegocioException;
import cl.duoc.backend.excepcion.CredencialesInvalidasException;
import cl.duoc.backend.excepcion.RecursoNoEncontradoException;
import cl.duoc.backend.modelo.Rol;
import cl.duoc.backend.modelo.Usuario;
import cl.duoc.backend.repositorio.RolRepositorio;
import cl.duoc.backend.repositorio.UsuarioRepositorio;
import cl.duoc.backend.seguridad.ServicioJwt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacionServicio {

	private final UsuarioRepositorio usuarioRepositorio;
	private final RolRepositorio rolRepositorio;
	private final PasswordEncoder codificadorClaves;
	private final AuthenticationManager administradorAutenticacion;
	private final ServicioJwt servicioJwt;
	private final long expiracionMs;

	public AutenticacionServicio(
			UsuarioRepositorio usuarioRepositorio,
			RolRepositorio rolRepositorio,
			PasswordEncoder codificadorClaves,
			AuthenticationManager administradorAutenticacion,
			ServicioJwt servicioJwt,
			@Value("${jwt.expiracion-ms}") long expiracionMs) {
		this.usuarioRepositorio = usuarioRepositorio;
		this.rolRepositorio = rolRepositorio;
		this.codificadorClaves = codificadorClaves;
		this.administradorAutenticacion = administradorAutenticacion;
		this.servicioJwt = servicioJwt;
		this.expiracionMs = expiracionMs;
	}

	@Transactional
	public TokenSalidaDTO registrar(RegistroEntradaDTO entrada) {
		if (usuarioRepositorio.existsByCorreo(entrada.getCorreo())) {
			throw new ConflictoNegocioException("Ya existe un usuario con ese correo");
		}
		Rol rolCliente = rolRepositorio.findByNombre("CLIENTE")
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el rol CLIENTE"));
		Usuario usuario = new Usuario();
		usuario.setNombre(entrada.getNombre());
		usuario.setCorreo(entrada.getCorreo());
		usuario.setClaveHash(codificadorClaves.encode(entrada.getClave()));
		usuario.setActivo(true);
		usuario.setRol(rolCliente);
		return crearRespuestaToken(usuarioRepositorio.save(usuario));
	}

	@Transactional(readOnly = true)
	public TokenSalidaDTO iniciarSesion(LoginEntradaDTO entrada) {
		try {
			administradorAutenticacion.authenticate(new UsernamePasswordAuthenticationToken(
					entrada.getCorreo(), entrada.getClave()));
		} catch (AuthenticationException excepcion) {
			throw new CredencialesInvalidasException("Correo o clave inválidos");
		}
		Usuario usuario = usuarioRepositorio.findByCorreo(entrada.getCorreo())
				.orElseThrow(() -> new CredencialesInvalidasException("Correo o clave inválidos"));
		return crearRespuestaToken(usuario);
	}

	@Transactional(readOnly = true)
	public UsuarioSalidaDTO obtenerPerfil(String correo) {
		Usuario usuario = usuarioRepositorio.findByCorreo(correo)
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el usuario"));
		return convertirUsuario(usuario);
	}

	private TokenSalidaDTO crearRespuestaToken(Usuario usuario) {
		return new TokenSalidaDTO(servicioJwt.crearToken(usuario), "Bearer", expiracionMs,
				convertirUsuario(usuario));
	}

	private UsuarioSalidaDTO convertirUsuario(Usuario usuario) {
		return new UsuarioSalidaDTO(usuario.getId(), usuario.getNombre(), usuario.getCorreo(),
				usuario.getActivo(), usuario.getRol().getId(), usuario.getRol().getNombre());
	}
}

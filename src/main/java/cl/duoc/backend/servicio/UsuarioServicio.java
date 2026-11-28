package cl.duoc.backend.servicio;

import cl.duoc.backend.dto.UsuarioEntradaDTO;
import cl.duoc.backend.dto.UsuarioSalidaDTO;
import cl.duoc.backend.excepcion.AccesoDenegadoException;
import cl.duoc.backend.excepcion.ConflictoNegocioException;
import cl.duoc.backend.excepcion.RecursoNoEncontradoException;
import cl.duoc.backend.modelo.Rol;
import cl.duoc.backend.modelo.Usuario;
import cl.duoc.backend.repositorio.RolRepositorio;
import cl.duoc.backend.repositorio.UsuarioRepositorio;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioServicio {

	private final UsuarioRepositorio usuarioRepositorio;
	private final RolRepositorio rolRepositorio;
	private final PasswordEncoder codificadorClaves;

	public UsuarioServicio(
			UsuarioRepositorio usuarioRepositorio,
			RolRepositorio rolRepositorio,
			PasswordEncoder codificadorClaves) {
		this.usuarioRepositorio = usuarioRepositorio;
		this.rolRepositorio = rolRepositorio;
		this.codificadorClaves = codificadorClaves;
	}

	@Transactional(readOnly = true)
	public List<UsuarioSalidaDTO> listar() {
		return usuarioRepositorio.findAll().stream().map(this::convertirUsuario).toList();
	}

	@Transactional(readOnly = true)
	public UsuarioSalidaDTO obtener(Long id, Authentication autenticacion) {
		Usuario usuario = buscarUsuario(id);
		if (!esAdministrador(autenticacion) && !usuario.getCorreo().equals(autenticacion.getName())) {
			throw new AccesoDenegadoException("No tienes permiso para consultar este usuario");
		}
		return convertirUsuario(usuario);
	}

	@Transactional
	public UsuarioSalidaDTO crear(UsuarioEntradaDTO entrada) {
		if (usuarioRepositorio.existsByCorreo(entrada.getCorreo())) {
			throw new ConflictoNegocioException("Ya existe un usuario con ese correo");
		}
		if (entrada.getClave() == null || entrada.getClave().isBlank()) {
			throw new ConflictoNegocioException("La clave es obligatoria para crear un usuario");
		}
		if (entrada.getRolId() == null) {
			throw new ConflictoNegocioException("El rol es obligatorio para crear un usuario");
		}
		Rol rol = rolRepositorio.findById(entrada.getRolId())
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el rol solicitado"));
		Usuario usuario = new Usuario();
		usuario.setNombre(entrada.getNombre());
		usuario.setCorreo(entrada.getCorreo());
		usuario.setClaveHash(codificadorClaves.encode(entrada.getClave()));
		usuario.setActivo(entrada.getActivo() == null ? true : entrada.getActivo());
		usuario.setRol(rol);
		return convertirUsuario(usuarioRepositorio.save(usuario));
	}

	@Transactional
	public UsuarioSalidaDTO actualizar(Long id, UsuarioEntradaDTO entrada, Authentication autenticacion) {
		Usuario usuario = buscarUsuario(id);
		boolean administrador = esAdministrador(autenticacion);
		if (!administrador && !usuario.getCorreo().equals(autenticacion.getName())) {
			throw new AccesoDenegadoException("No tienes permiso para modificar este usuario");
		}
		usuarioRepositorio.findByCorreo(entrada.getCorreo())
				.filter(otroUsuario -> !otroUsuario.getId().equals(id))
				.ifPresent(otroUsuario -> {
					throw new ConflictoNegocioException("Ya existe un usuario con ese correo");
				});
		usuario.setNombre(entrada.getNombre());
		usuario.setCorreo(entrada.getCorreo());
		if (entrada.getClave() != null && !entrada.getClave().isBlank()) {
			usuario.setClaveHash(codificadorClaves.encode(entrada.getClave()));
		}
		if (administrador && entrada.getRolId() != null) {
			Rol rol = rolRepositorio.findById(entrada.getRolId())
					.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el rol solicitado"));
			usuario.setRol(rol);
		}
		if (administrador && entrada.getActivo() != null) {
			usuario.setActivo(entrada.getActivo());
		}
		return convertirUsuario(usuarioRepositorio.save(usuario));
	}

	@Transactional
	public void desactivar(Long id) {
		Usuario usuario = buscarUsuario(id);
		usuario.setActivo(false);
		usuarioRepositorio.save(usuario);
	}

	private Usuario buscarUsuario(Long id) {
		return usuarioRepositorio.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el usuario solicitado"));
	}

	private boolean esAdministrador(Authentication autenticacion) {
		return autenticacion.getAuthorities().stream()
				.anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_ADMINISTRADOR"));
	}

	private UsuarioSalidaDTO convertirUsuario(Usuario usuario) {
		return new UsuarioSalidaDTO(usuario.getId(), usuario.getNombre(), usuario.getCorreo(),
				usuario.getActivo(), usuario.getRol().getId(), usuario.getRol().getNombre());
	}
}

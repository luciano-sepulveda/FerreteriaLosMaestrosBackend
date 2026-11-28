package cl.duoc.backend.seguridad;

import cl.duoc.backend.modelo.Usuario;
import cl.duoc.backend.repositorio.UsuarioRepositorio;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DetallesUsuarioServicio implements UserDetailsService {

	private final UsuarioRepositorio usuarioRepositorio;

	public DetallesUsuarioServicio(UsuarioRepositorio usuarioRepositorio) {
		this.usuarioRepositorio = usuarioRepositorio;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
		Usuario usuario = usuarioRepositorio.findByCorreo(correo)
				.orElseThrow(() -> new UsernameNotFoundException("No se encontró el usuario"));
		String autoridad = "ROLE_" + usuario.getRol().getNombre().replaceFirst("^ROLE_", "");
		return new User(usuario.getCorreo(), usuario.getClaveHash(), Boolean.TRUE.equals(usuario.getActivo()),
				true, true, true, List.of(new SimpleGrantedAuthority(autoridad)));
	}
}

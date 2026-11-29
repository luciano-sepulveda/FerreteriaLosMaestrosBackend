package cl.duoc.backend.seguridad;

import cl.duoc.backend.modelo.Usuario;
import cl.duoc.backend.repositorio.UsuarioRepositorio;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class FiltroAutenticacionJwt extends OncePerRequestFilter {

	private final ServicioJwt servicioJwt;
	private final UsuarioRepositorio usuarioRepositorio;

	public FiltroAutenticacionJwt(ServicioJwt servicioJwt, UsuarioRepositorio usuarioRepositorio) {
		this.servicioJwt = servicioJwt;
		this.usuarioRepositorio = usuarioRepositorio;
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest solicitud,
			HttpServletResponse respuesta,
			FilterChain cadena) throws ServletException, IOException {
		String encabezadoAutorizacion = solicitud.getHeader("Authorization");
		if (encabezadoAutorizacion == null || !encabezadoAutorizacion.startsWith("Bearer ")) {
			cadena.doFilter(solicitud, respuesta);
			return;
		}
		Claims reclamos;
		try {
			reclamos = servicioJwt.validarYObtenerReclamos(encabezadoAutorizacion.substring(7));
		} catch (JwtException | IllegalArgumentException excepcion) {
			SecurityContextHolder.clearContext();
			cadena.doFilter(solicitud, respuesta);
			return;
		}
		Optional<Usuario> usuarioEncontrado = usuarioRepositorio.findByCorreo(reclamos.getSubject());
		if (usuarioEncontrado.isEmpty() || !Boolean.TRUE.equals(usuarioEncontrado.get().getActivo())) {
			SecurityContextHolder.clearContext();
			cadena.doFilter(solicitud, respuesta);
			return;
		}
		Usuario usuario = usuarioEncontrado.get();
		String rol = usuario.getRol().getNombre().replaceFirst("^ROLE_", "");
		UsernamePasswordAuthenticationToken autenticacion = new UsernamePasswordAuthenticationToken(
				reclamos.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
		autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(solicitud));
		SecurityContextHolder.getContext().setAuthentication(autenticacion);
		cadena.doFilter(solicitud, respuesta);
	}
}

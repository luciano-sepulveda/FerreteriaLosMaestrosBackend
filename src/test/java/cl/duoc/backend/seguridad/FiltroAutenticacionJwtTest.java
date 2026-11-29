package cl.duoc.backend.seguridad;

import cl.duoc.backend.modelo.Rol;
import cl.duoc.backend.modelo.Usuario;
import cl.duoc.backend.repositorio.UsuarioRepositorio;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FiltroAutenticacionJwtTest {

	private static final String CORREO = "persona@ejemplo.cl";

	@Mock
	private ServicioJwt servicioJwt;

	@Mock
	private UsuarioRepositorio usuarioRepositorio;

	private FiltroAutenticacionJwt filtro;

	@BeforeEach
	void configurar() {
		SecurityContextHolder.clearContext();
		filtro = new FiltroAutenticacionJwt(servicioJwt, usuarioRepositorio);
	}

	@AfterEach
	void limpiarContexto() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void noAutenticaCuandoElUsuarioNoExiste() throws Exception {
		configurarReclamos();
		when(usuarioRepositorio.findByCorreo(CORREO)).thenReturn(Optional.empty());

		filtro.doFilter(crearSolicitud(), new MockHttpServletResponse(), new MockFilterChain());

		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	void noAutenticaCuandoElUsuarioEstaInactivo() throws Exception {
		configurarReclamos();
		Usuario usuario = new Usuario();
		usuario.setActivo(false);
		when(usuarioRepositorio.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));

		filtro.doFilter(crearSolicitud(), new MockHttpServletResponse(), new MockFilterChain());

		assertNull(SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	void autenticaConElRolActualDeLaBaseDeDatos() throws Exception {
		configurarReclamos();
		Usuario usuario = new Usuario();
		usuario.setActivo(true);
		usuario.setRol(new Rol(1L, "VENDEDOR"));
		when(usuarioRepositorio.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));

		filtro.doFilter(crearSolicitud(), new MockHttpServletResponse(), new MockFilterChain());

		assertEquals(CORREO, SecurityContextHolder.getContext().getAuthentication().getName());
		assertEquals("ROLE_VENDEDOR", SecurityContextHolder.getContext().getAuthentication()
				.getAuthorities().iterator().next().getAuthority());
	}

	private Claims configurarReclamos() {
		Claims reclamos = mock(Claims.class);
		when(servicioJwt.validarYObtenerReclamos("token-prueba")).thenReturn(reclamos);
		when(reclamos.getSubject()).thenReturn(CORREO);
		return reclamos;
	}

	private MockHttpServletRequest crearSolicitud() {
		MockHttpServletRequest solicitud = new MockHttpServletRequest();
		solicitud.addHeader("Authorization", "Bearer token-prueba");
		return solicitud;
	}
}

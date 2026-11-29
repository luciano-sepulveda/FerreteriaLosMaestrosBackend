package cl.duoc.backend.controlador;

import cl.duoc.backend.dto.RolSalidaDTO;
import cl.duoc.backend.modelo.Rol;
import cl.duoc.backend.repositorio.RolRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RolControladorTest {

	@Mock
	private RolRepositorio rolRepositorio;

	private RolControlador controlador;

	@BeforeEach
	void configurar() {
		controlador = new RolControlador(rolRepositorio);
	}

	@Test
	void listarDevuelveLosIdentificadoresYNombresDeRoles() {
		when(rolRepositorio.findAll()).thenReturn(List.of(
				new Rol(1L, "ADMINISTRADOR"),
				new Rol(2L, "VENDEDOR")));

		ResponseEntity<List<RolSalidaDTO>> respuesta = controlador.listar();

		assertEquals(HttpStatus.OK, respuesta.getStatusCode());
		assertNotNull(respuesta.getBody());
		assertEquals(2, respuesta.getBody().size());
		assertEquals(1L, respuesta.getBody().get(0).getId());
		assertEquals("ADMINISTRADOR", respuesta.getBody().get(0).getNombre());
		assertEquals(2L, respuesta.getBody().get(1).getId());
		assertEquals("VENDEDOR", respuesta.getBody().get(1).getNombre());
	}
}

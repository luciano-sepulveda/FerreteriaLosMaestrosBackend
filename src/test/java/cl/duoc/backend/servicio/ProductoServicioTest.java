package cl.duoc.backend.servicio;

import cl.duoc.backend.dto.ProductoEntradaDTO;
import cl.duoc.backend.dto.ProductoSalidaDTO;
import cl.duoc.backend.excepcion.RecursoNoEncontradoException;
import cl.duoc.backend.modelo.Producto;
import cl.duoc.backend.repositorio.ProductoRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServicioTest {

	@Mock
	private ProductoRepositorio productoRepositorio;

	private ProductoServicio servicio;

	@BeforeEach
	void configurar() {
		servicio = new ProductoServicio(productoRepositorio);
	}

	@Test
	void crearGuardaCodigoYStockMinimo() {
		ProductoEntradaDTO entrada = new ProductoEntradaDTO("Martillo", "Mango reforzado", "Herramientas",
				new BigDecimal("8990.00"), 30, "https://ferreteria.cl/imagenes/martillo.jpg", "HER-001", 10);
		when(productoRepositorio.save(any(Producto.class)))
				.thenAnswer(invocacion -> invocacion.getArgument(0));

		ProductoSalidaDTO salida = servicio.crear(entrada);

		ArgumentCaptor<Producto> productoGuardado = ArgumentCaptor.forClass(Producto.class);
		verify(productoRepositorio).save(productoGuardado.capture());
		assertEquals("HER-001", productoGuardado.getValue().getCodigo());
		assertEquals(10, productoGuardado.getValue().getStockMinimo());
		assertEquals("HER-001", salida.getCodigo());
		assertEquals(10, salida.getStockMinimo());
	}

	@Test
	void convertirProductoDevuelveCincoCuandoStockMinimoEsNulo() {
		Producto producto = new Producto();
		producto.setId(1L);
		producto.setCodigo("HER-001");
		producto.setActivo(true);
		when(productoRepositorio.findAllByActivoTrue()).thenReturn(List.of(producto));

		ProductoSalidaDTO salida = servicio.listarActivos().get(0);

		assertEquals("HER-001", salida.getCodigo());
		assertEquals(5, salida.getStockMinimo());
	}

	@Test
	void actualizarProductoInactivoLanzaRecursoNoEncontrado() {
		Producto producto = new Producto();
		producto.setActivo(false);
		when(productoRepositorio.findById(1L)).thenReturn(Optional.of(producto));
		ProductoEntradaDTO entrada = new ProductoEntradaDTO();

		assertThrows(RecursoNoEncontradoException.class, () -> servicio.actualizar(1L, entrada));
		verify(productoRepositorio, never()).save(any(Producto.class));
	}
}

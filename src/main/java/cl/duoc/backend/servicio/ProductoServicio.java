package cl.duoc.backend.servicio;

import cl.duoc.backend.dto.ProductoEntradaDTO;
import cl.duoc.backend.dto.ProductoSalidaDTO;
import cl.duoc.backend.excepcion.RecursoNoEncontradoException;
import cl.duoc.backend.modelo.Producto;
import cl.duoc.backend.repositorio.ProductoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoServicio {

	private final ProductoRepositorio productoRepositorio;

	public ProductoServicio(ProductoRepositorio productoRepositorio) {
		this.productoRepositorio = productoRepositorio;
	}

	@Transactional(readOnly = true)
	public List<ProductoSalidaDTO> listarActivos() {
		return productoRepositorio.findAllByActivoTrue().stream().map(this::convertirProducto).toList();
	}

	@Transactional(readOnly = true)
	public ProductoSalidaDTO obtenerActivo(Long id) {
		Producto producto = productoRepositorio.findById(id)
				.filter(Producto::getActivo)
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el producto solicitado"));
		return convertirProducto(producto);
	}

	@Transactional
	public ProductoSalidaDTO crear(ProductoEntradaDTO entrada) {
		Producto producto = new Producto();
		actualizarDatos(producto, entrada);
		producto.setActivo(true);
		return convertirProducto(productoRepositorio.save(producto));
	}

	@Transactional
	public ProductoSalidaDTO actualizar(Long id, ProductoEntradaDTO entrada) {
		Producto producto = productoRepositorio.findById(id)
				.filter(Producto::getActivo)
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el producto solicitado"));
		actualizarDatos(producto, entrada);
		return convertirProducto(productoRepositorio.save(producto));
	}

	@Transactional
	public void desactivar(Long id) {
		Producto producto = productoRepositorio.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el producto solicitado"));
		producto.setActivo(false);
		productoRepositorio.save(producto);
	}

	private void actualizarDatos(Producto producto, ProductoEntradaDTO entrada) {
		producto.setNombre(entrada.getNombre());
		producto.setDescripcion(entrada.getDescripcion());
		producto.setCategoria(entrada.getCategoria());
		producto.setPrecio(entrada.getPrecio());
		producto.setStock(entrada.getStock());
		producto.setImagenUrl(entrada.getImagenUrl());
		producto.setCodigo(entrada.getCodigo());
		producto.setStockMinimo(entrada.getStockMinimo());
	}

	private ProductoSalidaDTO convertirProducto(Producto producto) {
		return new ProductoSalidaDTO(producto.getId(), producto.getNombre(), producto.getDescripcion(),
				producto.getCategoria(), producto.getPrecio(), producto.getStock(), producto.getImagenUrl(),
				producto.getActivo(), producto.getCodigo(),
				producto.getStockMinimo() == null ? 5 : producto.getStockMinimo());
	}
}

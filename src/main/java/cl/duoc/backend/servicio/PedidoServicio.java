package cl.duoc.backend.servicio;

import cl.duoc.backend.dto.DetallePedidoEntradaDTO;
import cl.duoc.backend.dto.DetallePedidoSalidaDTO;
import cl.duoc.backend.dto.PedidoEntradaDTO;
import cl.duoc.backend.dto.PedidoSalidaDTO;
import cl.duoc.backend.excepcion.AccesoDenegadoException;
import cl.duoc.backend.excepcion.ConflictoNegocioException;
import cl.duoc.backend.excepcion.RecursoNoEncontradoException;
import cl.duoc.backend.modelo.DetallePedido;
import cl.duoc.backend.modelo.Pedido;
import cl.duoc.backend.modelo.Producto;
import cl.duoc.backend.modelo.Usuario;
import cl.duoc.backend.repositorio.PedidoRepositorio;
import cl.duoc.backend.repositorio.ProductoRepositorio;
import cl.duoc.backend.repositorio.UsuarioRepositorio;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class PedidoServicio {

	private static final Set<String> ESTADOS_VALIDOS = Set.of(
			"PENDIENTE", "CONFIRMADO", "EN_PREPARACION", "ENTREGADO", "CANCELADO");
	private final PedidoRepositorio pedidoRepositorio;
	private final ProductoRepositorio productoRepositorio;
	private final UsuarioRepositorio usuarioRepositorio;

	public PedidoServicio(
			PedidoRepositorio pedidoRepositorio,
			ProductoRepositorio productoRepositorio,
			UsuarioRepositorio usuarioRepositorio) {
		this.pedidoRepositorio = pedidoRepositorio;
		this.productoRepositorio = productoRepositorio;
		this.usuarioRepositorio = usuarioRepositorio;
	}

	@Transactional
	public PedidoSalidaDTO crear(PedidoEntradaDTO entrada, String correoUsuario) {
		Usuario usuario = usuarioRepositorio.findByCorreo(correoUsuario)
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el usuario autenticado"));
		Pedido pedido = new Pedido();
		pedido.setUsuario(usuario);
		pedido.setFechaCreacion(LocalDateTime.now());
		pedido.setEstado("PENDIENTE");
		pedido.setDireccionEntrega(entrada.getDireccionEntrega());
		BigDecimal total = BigDecimal.ZERO;
		List<DetallePedidoEntradaDTO> detallesOrdenados = entrada.getDetalles().stream()
				.sorted(Comparator.comparing(DetallePedidoEntradaDTO::getProductoId))
				.toList();
		for (DetallePedidoEntradaDTO entradaDetalle : detallesOrdenados) {
			Producto producto = productoRepositorio.findByIdConBloqueo(entradaDetalle.getProductoId())
					.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró uno de los productos"));
			if (!Boolean.TRUE.equals(producto.getActivo())) {
				throw new ConflictoNegocioException("El producto " + producto.getNombre() + " no está disponible");
			}
			if (entradaDetalle.getCantidad() > producto.getStock()) {
				throw new ConflictoNegocioException(
						"Stock insuficiente para el producto " + producto.getNombre());
			}
			producto.setStock(producto.getStock() - entradaDetalle.getCantidad());
			BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(entradaDetalle.getCantidad()));
			DetallePedido detalle = new DetallePedido();
			detalle.setPedido(pedido);
			detalle.setProducto(producto);
			detalle.setCantidad(entradaDetalle.getCantidad());
			detalle.setPrecioUnitario(producto.getPrecio());
			detalle.setSubtotal(subtotal);
			pedido.getDetalles().add(detalle);
			total = total.add(subtotal);
		}
		pedido.setTotal(total);
		return convertirPedido(pedidoRepositorio.save(pedido));
	}

	@Transactional(readOnly = true)
	public List<PedidoSalidaDTO> listar(Authentication autenticacion) {
		if (esAdministradorOVendedor(autenticacion)) {
			return pedidoRepositorio.findAll().stream().map(this::convertirPedido).toList();
		}
		Usuario usuario = usuarioRepositorio.findByCorreo(autenticacion.getName())
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el usuario autenticado"));
		return pedidoRepositorio.findAllByUsuarioId(usuario.getId()).stream().map(this::convertirPedido).toList();
	}

	@Transactional(readOnly = true)
	public PedidoSalidaDTO obtener(Long id, Authentication autenticacion) {
		Pedido pedido = buscarPedido(id);
		if (!esAdministradorOVendedor(autenticacion)
				&& !pedido.getUsuario().getCorreo().equals(autenticacion.getName())) {
			throw new AccesoDenegadoException("No tienes permiso para consultar este pedido");
		}
		return convertirPedido(pedido);
	}

	@Transactional
	public PedidoSalidaDTO actualizarEstado(Long id, String estadoSolicitado) {
		String estado = estadoSolicitado.trim().toUpperCase(Locale.ROOT);
		if (!ESTADOS_VALIDOS.contains(estado)) {
			throw new ConflictoNegocioException("El estado solicitado no es válido");
		}
		Pedido pedido = buscarPedido(id);
		if ("CANCELADO".equals(pedido.getEstado()) && !"CANCELADO".equals(estado)) {
			throw new ConflictoNegocioException("No se puede reactivar un pedido cancelado");
		}
		if ("CANCELADO".equals(estado) && !"CANCELADO".equals(pedido.getEstado())) {
			for (DetallePedido detalle : pedido.getDetalles()) {
				Producto producto = productoRepositorio.findByIdConBloqueo(detalle.getProducto().getId())
						.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró un producto del pedido"));
				producto.setStock(producto.getStock() + detalle.getCantidad());
			}
		}
		pedido.setEstado(estado);
		return convertirPedido(pedidoRepositorio.save(pedido));
	}

	private Pedido buscarPedido(Long id) {
		return pedidoRepositorio.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el pedido solicitado"));
	}

	private boolean esAdministradorOVendedor(Authentication autenticacion) {
		return autenticacion.getAuthorities().stream()
				.anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_ADMINISTRADOR")
						|| autoridad.getAuthority().equals("ROLE_VENDEDOR"));
	}

	private PedidoSalidaDTO convertirPedido(Pedido pedido) {
		List<DetallePedidoSalidaDTO> detalles = pedido.getDetalles().stream()
				.map(this::convertirDetalle)
				.toList();
		return new PedidoSalidaDTO(pedido.getId(), pedido.getUsuario().getId(), pedido.getFechaCreacion(),
				pedido.getEstado(), pedido.getTotal(), pedido.getDireccionEntrega(), detalles);
	}

	private DetallePedidoSalidaDTO convertirDetalle(DetallePedido detalle) {
		return new DetallePedidoSalidaDTO(detalle.getId(), detalle.getProducto().getId(),
				detalle.getProducto().getNombre(), detalle.getCantidad(), detalle.getPrecioUnitario(),
				detalle.getSubtotal());
	}
}

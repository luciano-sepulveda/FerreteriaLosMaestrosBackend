package cl.duoc.backend.configuracion;

import cl.duoc.backend.modelo.Producto;
import cl.duoc.backend.modelo.Rol;
import cl.duoc.backend.modelo.Usuario;
import cl.duoc.backend.repositorio.ProductoRepositorio;
import cl.duoc.backend.repositorio.RolRepositorio;
import cl.duoc.backend.repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
public class CargadorDatosIniciales implements CommandLineRunner {

	private final RolRepositorio rolRepositorio;
	private final UsuarioRepositorio usuarioRepositorio;
	private final ProductoRepositorio productoRepositorio;
	private final PasswordEncoder codificadorClaves;
	private final String claveAdminDemo;
	private final String claveVendedorDemo;
	private final String claveClienteDemo;

	public CargadorDatosIniciales(
			RolRepositorio rolRepositorio,
			UsuarioRepositorio usuarioRepositorio,
			ProductoRepositorio productoRepositorio,
			PasswordEncoder codificadorClaves,
			@Value("${CLAVE_ADMIN_DEMO:Admin1234!}") String claveAdminDemo,
			@Value("${CLAVE_VENDEDOR_DEMO:Vendedor1234!}") String claveVendedorDemo,
			@Value("${CLAVE_CLIENTE_DEMO:Cliente1234!}") String claveClienteDemo) {
		this.rolRepositorio = rolRepositorio;
		this.usuarioRepositorio = usuarioRepositorio;
		this.productoRepositorio = productoRepositorio;
		this.codificadorClaves = codificadorClaves;
		this.claveAdminDemo = claveAdminDemo;
		this.claveVendedorDemo = claveVendedorDemo;
		this.claveClienteDemo = claveClienteDemo;
	}

	@Override
	@Transactional
	public void run(String... argumentos) {
		Rol rolAdministrador = obtenerOCrearRol("ADMINISTRADOR");
		Rol rolVendedor = obtenerOCrearRol("VENDEDOR");
		Rol rolCliente = obtenerOCrearRol("CLIENTE");
		crearUsuarioSiNoExiste("Administrador", "admin@ferreteria.cl", claveAdminDemo, rolAdministrador);
		crearUsuarioSiNoExiste("Vendedor", "vendedor@ferreteria.cl", claveVendedorDemo, rolVendedor);
		crearUsuarioSiNoExiste("Cliente", "cliente@ferreteria.cl", claveClienteDemo, rolCliente);
		crearProductoSiNoExiste("Martillo de acero", "Martillo con mango reforzado", "Herramientas",
				"8990.00", 30, "https://ferreteria.cl/imagenes/martillo.jpg", "HER-001", 10);
		crearProductoSiNoExiste("Taladro eléctrico", "Taladro percutor de uso doméstico", "Herramientas",
				"45990.00", 15, "https://ferreteria.cl/imagenes/taladro.jpg", "HER-002", 5);
		crearProductoSiNoExiste("Tornillos para madera", "Caja de tornillos galvanizados", "Fijaciones",
				"2990.00", 100, "https://ferreteria.cl/imagenes/tornillos.jpg", "FIJ-001", 20);
	}

	private Rol obtenerOCrearRol(String nombre) {
		return rolRepositorio.findByNombre(nombre).orElseGet(() -> {
			Rol rol = new Rol();
			rol.setNombre(nombre);
			return rolRepositorio.save(rol);
		});
	}

	private void crearUsuarioSiNoExiste(String nombre, String correo, String clave, Rol rol) {
		if (!usuarioRepositorio.existsByCorreo(correo)) {
			Usuario usuario = new Usuario();
			usuario.setNombre(nombre);
			usuario.setCorreo(correo);
			usuario.setClaveHash(codificadorClaves.encode(clave));
			usuario.setActivo(true);
			usuario.setRol(rol);
			usuarioRepositorio.save(usuario);
		}
	}

	private void crearProductoSiNoExiste(
			String nombre,
			String descripcion,
			String categoria,
			String precio,
			Integer stock,
			String imagenUrl,
			String codigo,
			Integer stockMinimo) {
		Producto existente = productoRepositorio.findByNombre(nombre).orElse(null);
		if (existente != null) {
			boolean actualizado = false;
			if (existente.getCodigo() == null) {
				existente.setCodigo(codigo);
				actualizado = true;
			}
			if (existente.getStockMinimo() == null) {
				existente.setStockMinimo(stockMinimo);
				actualizado = true;
			}
			if (actualizado) {
				productoRepositorio.save(existente);
			}
		} else {
			Producto producto = new Producto();
			producto.setNombre(nombre);
			producto.setDescripcion(descripcion);
			producto.setCategoria(categoria);
			producto.setPrecio(new BigDecimal(precio));
			producto.setStock(stock);
			producto.setCodigo(codigo);
			producto.setStockMinimo(stockMinimo);
			producto.setImagenUrl(imagenUrl);
			producto.setActivo(true);
			productoRepositorio.save(producto);
		}
	}
}

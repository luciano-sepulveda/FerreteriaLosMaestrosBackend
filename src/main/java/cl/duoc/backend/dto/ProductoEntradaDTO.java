package cl.duoc.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ProductoEntradaDTO {

	@Schema(description = "Nombre del producto", example = "Taladro inalámbrico")
	@NotBlank(message = "El nombre es obligatorio")
	@Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
	private String nombre;

	@Schema(description = "Descripción del producto", example = "Taladro de uso doméstico de 18 V")
	@Size(max = 500, message = "La descripción no puede superar 500 caracteres")
	private String descripcion;

	@Schema(description = "Categoría del producto", example = "Herramientas")
	@NotBlank(message = "La categoría es obligatoria")
	@Size(max = 100, message = "La categoría no puede superar 100 caracteres")
	private String categoria;

	@Schema(description = "Precio unitario en pesos chilenos", example = "45990.00")
	@NotNull(message = "El precio es obligatorio")
	@DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
	@Digits(integer = 10, fraction = 2, message = "El precio debe tener hasta 10 enteros y 2 decimales")
	private BigDecimal precio;

	@Schema(description = "Unidades disponibles en inventario", example = "15")
	@NotNull(message = "El stock es obligatorio")
	@Min(value = 0, message = "El stock no puede ser negativo")
	private Integer stock;

	@Schema(description = "Código opcional del producto", example = "HER-002")
	@Size(max = 50, message = "El código no puede superar 50 caracteres")
	private String codigo;

	@Schema(description = "Cantidad que activa la alerta de stock bajo", example = "5")
	@Min(value = 0, message = "El stock mínimo no puede ser negativo")
	private Integer stockMinimo;

	@Schema(description = "URL opcional de la imagen del producto", example = "https://ejemplo.cl/imagenes/taladro.jpg")
	@Size(max = 500, message = "La URL de imagen no puede superar 500 caracteres")
	private String imagenUrl;

	public ProductoEntradaDTO() {
	}

	public ProductoEntradaDTO(String nombre, String descripcion, String categoria, BigDecimal precio,
			Integer stock, String imagenUrl, String codigo, Integer stockMinimo) {
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.categoria = categoria;
		this.precio = precio;
		this.stock = stock;
		this.imagenUrl = imagenUrl;
		this.codigo = codigo;
		this.stockMinimo = stockMinimo;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public BigDecimal getPrecio() {
		return precio;
	}

	public void setPrecio(BigDecimal precio) {
		this.precio = precio;
	}

	public Integer getStock() {
		return stock;
	}

	public void setStock(Integer stock) {
		this.stock = stock;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public Integer getStockMinimo() {
		return stockMinimo;
	}

	public void setStockMinimo(Integer stockMinimo) {
		this.stockMinimo = stockMinimo;
	}

	public String getImagenUrl() {
		return imagenUrl;
	}

	public void setImagenUrl(String imagenUrl) {
		this.imagenUrl = imagenUrl;
	}
}

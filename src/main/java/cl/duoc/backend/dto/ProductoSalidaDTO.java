package cl.duoc.backend.dto;

import java.math.BigDecimal;

public class ProductoSalidaDTO {

	private Long id;
	private String nombre;
	private String descripcion;
	private String categoria;
	private BigDecimal precio;
	private Integer stock;
	private String codigo;
	private Integer stockMinimo;
	private String imagenUrl;
	private Boolean activo;

	public ProductoSalidaDTO() {
	}

	public ProductoSalidaDTO(Long id, String nombre, String descripcion, String categoria, BigDecimal precio,
			Integer stock, String imagenUrl, Boolean activo, String codigo, Integer stockMinimo) {
		this.id = id;
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.categoria = categoria;
		this.precio = precio;
		this.stock = stock;
		this.imagenUrl = imagenUrl;
		this.activo = activo;
		this.codigo = codigo;
		this.stockMinimo = stockMinimo;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public Boolean getActivo() {
		return activo;
	}

	public void setActivo(Boolean activo) {
		this.activo = activo;
	}
}

package com.techlab.productos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.techlab.categorias.Categoria;
import com.techlab.excepciones.StockInsuficienteException;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

// Producto, Bebida y Comida van en una sola tabla "producto";
// la columna "tipo" indica cuál es cada uno (GENERAL, BEBIDA o COMIDA).
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
@DiscriminatorValue("GENERAL")
// En el JSON también viaja "tipo"; si no viene, se toma como producto general.
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "tipo", defaultImpl = Producto.class)
@JsonSubTypes({
	@JsonSubTypes.Type(value = Bebida.class, name = "BEBIDA"),
	@JsonSubTypes.Type(value = Comida.class, name = "COMIDA")
})
@JsonTypeName("GENERAL")
public class Producto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private Integer id;

	@NotBlank(message = "El nombre es obligatorio.")
	private String nombre;

	@Column(length = 1000)
	private String descripcion;

	@Positive(message = "El precio debe ser mayor a 0.")
	private double precio;

	@PositiveOrZero(message = "El stock no puede ser negativo.")
	private int stock;

	@Column(length = 1000)
	private String imagenUrl;

	@ManyToOne
	@JoinColumn(name = "categoria_id")
	private Categoria categoria;

	// JPA y Jackson necesitan un constructor vacío
	public Producto() {
	}

	public Producto(String nombre, double precio, int stock) {
		setNombre(nombre);
		setPrecio(precio);
		setStock(stock);
	}

	public void setNombre(String nombre) {
		if (nombre == null || nombre.isBlank()) {
			throw new IllegalArgumentException("El nombre es obligatorio.");
		}
		this.nombre = nombre.trim();
	}

	public void setPrecio(double precio) {
		if (precio <= 0) {
			throw new IllegalArgumentException("El precio debe ser mayor a 0.");
		}
		this.precio = precio;
	}

	public void setStock(int stock) {
		if (stock < 0) {
			throw new IllegalArgumentException("El stock no puede ser negativo.");
		}
		this.stock = stock;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public void setImagenUrl(String imagenUrl) {
		this.imagenUrl = imagenUrl;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	public void descontarStock(int cantidad) throws StockInsuficienteException {
		if (cantidad > this.stock) {
			throw new StockInsuficienteException(
					"Stock insuficiente de " + nombre + ". Disponible: " + stock);
		}
		this.stock -= cantidad;
	}

	public void reponerStock(int cantidad) {
		this.stock += cantidad;
	}

	public Integer getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public double getPrecio() {
		return precio;
	}

	public int getStock() {
		return stock;
	}

	public String getImagenUrl() {
		return imagenUrl;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	@Override
	public String toString() {
		return "Producto #" + id + "\n" +
				"Nombre: " + nombre + "\n" +
				"Precio: $" + String.format("%.2f", precio) + "\n" +
				"Stock: " + stock;
	}
}
package com.techlab.pedidos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.techlab.productos.Producto;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class LineaPedido {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	// @JsonIgnore evita un bucle infinito en el JSON (pedido -> línea -> pedido -> ...)
	@ManyToOne
	@JoinColumn(name = "pedido_id")
	@JsonIgnore
	private Pedido pedido;

	@ManyToOne
	@JoinColumn(name = "producto_id")
	private Producto producto;

	private int cantidad;

	// Se guarda el precio del momento: si después cambia, el pedido no se altera
	private double precioUnitario;

	public LineaPedido() {
	}

	public LineaPedido(Producto producto, int cantidad) {
		if (cantidad <= 0) {
			throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
		}
		this.producto = producto;
		this.cantidad = cantidad;
		this.precioUnitario = producto.getPrecio();
	}

	public double costoTotal() {
		return this.cantidad * this.precioUnitario;
	}

	public double getSubtotal() {
		return costoTotal();
	}

	void setPedido(Pedido pedido) {
		this.pedido = pedido;
	}

	public Integer getId() {
		return id;
	}

	public Pedido getPedido() {
		return pedido;
	}

	public Producto getProducto() {
		return producto;
	}

	public int getCantidad() {
		return cantidad;
	}

	public double getPrecioUnitario() {
		return precioUnitario;
	}
}
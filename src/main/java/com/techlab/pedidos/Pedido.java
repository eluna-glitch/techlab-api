package com.techlab.pedidos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.techlab.excepciones.StockInsuficienteException;
import com.techlab.productos.Producto;
import com.techlab.usuarios.Usuario;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Pedido {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private LocalDateTime fecha;

	@Enumerated(EnumType.STRING)
	private EstadoPedido estado;

	@ManyToOne
	@JoinColumn(name = "usuario_id")
	private Usuario usuario;

	@OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	private List<LineaPedido> lineas = new ArrayList<LineaPedido>();

	public Pedido() {
	}

	public Pedido(Usuario usuario) {
		this.usuario = usuario;
		this.fecha = LocalDateTime.now();
		this.estado = EstadoPedido.PENDIENTE;
	}

	public void agregarLinea(LineaPedido linea) {
		linea.setPedido(this);
		this.lineas.add(linea);
	}

	public double calcularTotal() {
		double total = 0;
		for (int i = 0; i < this.lineas.size(); i++) {
			total += this.lineas.get(i).costoTotal();
		}
		return total;
	}

	public double getTotal() {
		return calcularTotal();
	}

	public void descontarStock() throws StockInsuficienteException {
		for (int i = 0; i < this.lineas.size(); i++) {
			LineaPedido linea = this.lineas.get(i);
			linea.getProducto().descontarStock(linea.getCantidad());
		}
	}

	public void reponerStock() {
		for (int i = 0; i < this.lineas.size(); i++) {
			LineaPedido linea = this.lineas.get(i);
			linea.getProducto().reponerStock(linea.getCantidad());
		}
	}

	public int cantidadPedidaDe(Producto producto) {
		int total = 0;
		for (int i = 0; i < this.lineas.size(); i++) {
			if (this.lineas.get(i).getProducto().getId().equals(producto.getId())) {
				total += this.lineas.get(i).getCantidad();
			}
		}
		return total;
	}

	public boolean estaVacio() {
		return this.lineas.isEmpty();
	}

	public Integer getId() {
		return id;
	}

	public LocalDateTime getFecha() {
		return fecha;
	}

	public EstadoPedido getEstado() {
		return estado;
	}

	public void setEstado(EstadoPedido estado) {
		this.estado = estado;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public List<LineaPedido> getLineas() {
		return lineas;
	}
}
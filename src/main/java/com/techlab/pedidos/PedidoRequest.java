package com.techlab.pedidos;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Lo que manda el frontend para crear un pedido:
public record PedidoRequest(
		@NotNull(message = "Falta el usuario.") Integer usuarioId,
		@NotEmpty(message = "El pedido no tiene productos.") List<@Valid Item> items) {

	public record Item(
			@NotNull(message = "Falta el ID del producto.") Integer productoId,
			@Positive(message = "La cantidad debe ser mayor a 0.") int cantidad) {
	}
}
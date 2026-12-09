package com.techlab.pedidos;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techlab.excepciones.StockInsuficienteException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

	private final PedidoService pedidoService;

	public PedidoController(PedidoService pedidoService) {
		this.pedidoService = pedidoService;
	}

	@GetMapping
	public List<Pedido> listar() {
		return pedidoService.listar();
	}

	@GetMapping("/{id}")
	public Pedido obtener(@PathVariable Integer id) {
		return pedidoService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Pedido> crear(@Valid @RequestBody PedidoRequest request)
			throws StockInsuficienteException {
		return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(request));
	}

	// PATCH /api/pedidos/3/estado  con  { "estado": "ENVIADO" }
	@PatchMapping("/{id}/estado")
	public Pedido cambiarEstado(@PathVariable Integer id, @Valid @RequestBody CambioEstado cambio) {
		return pedidoService.cambiarEstado(id, cambio.estado());
	}

	public record CambioEstado(@NotNull(message = "Falta el estado.") EstadoPedido estado) {
	}
}
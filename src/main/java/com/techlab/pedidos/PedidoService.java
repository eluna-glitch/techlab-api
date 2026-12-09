package com.techlab.pedidos;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.excepciones.StockInsuficienteException;
import com.techlab.productos.Producto;
import com.techlab.productos.ProductoService;
import com.techlab.usuarios.Usuario;
import com.techlab.usuarios.UsuarioRepository;

@Service
public class PedidoService {

	private final PedidoRepository pedidoRepository;
	private final UsuarioRepository usuarioRepository;
	private final ProductoService productoService;

	public PedidoService(PedidoRepository pedidoRepository, UsuarioRepository usuarioRepository,
			ProductoService productoService) {
		this.pedidoRepository = pedidoRepository;
		this.usuarioRepository = usuarioRepository;
		this.productoService = productoService;
	}

	public List<Pedido> listar() {
		return pedidoRepository.findAll();
	}

	public Pedido buscarPorId(Integer id) {
		return pedidoRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No existe el pedido con ID " + id));
	}

	public List<Pedido> listarPorUsuario(Integer usuarioId) {
		buscarUsuario(usuarioId);
		return pedidoRepository.findByUsuarioIdOrderByFechaDesc(usuarioId);
	}

	@Transactional(rollbackFor = StockInsuficienteException.class)
	public Pedido crear(PedidoRequest request) throws StockInsuficienteException {
		Usuario usuario = buscarUsuario(request.usuarioId());
		Pedido pedido = new Pedido(usuario);

		for (PedidoRequest.Item item : request.items()) {
			Producto producto = productoService.buscarPorId(item.productoId());
			int yaPedida = pedido.cantidadPedidaDe(producto);
			if (item.cantidad() + yaPedida > producto.getStock()) {
				throw new StockInsuficienteException("Stock insuficiente de " + producto.getNombre()
						+ ". Disponible: " + (producto.getStock() - yaPedida));
			}
			pedido.agregarLinea(new LineaPedido(producto, item.cantidad()));
		}

		pedido.descontarStock();
		return pedidoRepository.save(pedido);
	}

	@Transactional
	public Pedido cambiarEstado(Integer id, EstadoPedido nuevoEstado) {
		Pedido pedido = buscarPorId(id);
		EstadoPedido actual = pedido.getEstado();

		if (actual == EstadoPedido.CANCELADO || actual == EstadoPedido.ENTREGADO) {
			throw new IllegalArgumentException(
					"El pedido #" + id + " está " + actual + " y ya no se puede modificar.");
		}
		if (nuevoEstado == EstadoPedido.CANCELADO) {
			pedido.reponerStock();
		}
		pedido.setEstado(nuevoEstado);
		return pedidoRepository.save(pedido);
	}

	private Usuario buscarUsuario(Integer id) {
		return usuarioRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con ID " + id));
	}
}
package com.techlab.usuarios;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.pedidos.Pedido;
import com.techlab.pedidos.PedidoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

	private final UsuarioRepository usuarioRepository;
	private final PedidoService pedidoService;

	public UsuarioController(UsuarioRepository usuarioRepository, PedidoService pedidoService) {
		this.usuarioRepository = usuarioRepository;
		this.pedidoService = pedidoService;
	}

	@GetMapping
	public List<Usuario> listar() {
		return usuarioRepository.findAll();
	}

	@GetMapping("/{id}")
	public Usuario obtener(@PathVariable Integer id) {
		return usuarioRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con ID " + id));
	}

	@PostMapping
	public ResponseEntity<Usuario> crear(@Valid @RequestBody Usuario usuario) {
		usuario.setId(null);
		return ResponseEntity.status(HttpStatus.CREATED).body(usuarioRepository.save(usuario));
	}

	// GET /api/usuarios/5/pedidos -> historial de pedidos del usuario
	@GetMapping("/{id}/pedidos")
	public List<Pedido> historial(@PathVariable Integer id) {
		return pedidoService.listarPorUsuario(id);
	}
}
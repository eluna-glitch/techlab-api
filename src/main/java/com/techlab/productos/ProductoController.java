package com.techlab.productos;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

	private final ProductoService productoService;

	public ProductoController(ProductoService productoService) {
		this.productoService = productoService;
	}

	// GET /api/productos              -> todos
	// GET /api/productos?nombre=agua  -> búsqueda por nombre
	// GET /api/productos?categoria=2  -> por categoría
	@GetMapping
	public List<Producto> listar(@RequestParam(required = false) String nombre,
			@RequestParam(required = false) Integer categoria) {
		if (nombre != null && !nombre.isBlank()) {
			return productoService.buscarPorNombre(nombre);
		}
		if (categoria != null) {
			return productoService.buscarPorCategoria(categoria);
		}
		return productoService.listar();
	}

	@GetMapping("/{id}")
	public Producto obtener(@PathVariable Integer id) {
		return productoService.buscarPorId(id);
	}

	// GET /api/productos/stock-bajo?minimo=5 -> alerta de stock mínimo
	@GetMapping("/stock-bajo")
	public List<Producto> stockBajo(@RequestParam(defaultValue = "5") int minimo) {
		return productoService.stockBajo(minimo);
	}

	@PostMapping
	public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(productoService.agregar(producto));
	}

	@PutMapping("/{id}")
	public Producto actualizar(@PathVariable Integer id, @Valid @RequestBody Producto producto) {
		return productoService.actualizar(id, producto);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
		productoService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
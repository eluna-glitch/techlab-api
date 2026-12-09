package com.techlab.productos;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techlab.categorias.Categoria;
import com.techlab.categorias.CategoriaRepository;
import com.techlab.excepciones.RecursoNoEncontradoException;

@Service
public class ProductoService {

	private final ProductoRepository productoRepository;
	private final CategoriaRepository categoriaRepository;

	public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
		this.productoRepository = productoRepository;
		this.categoriaRepository = categoriaRepository;
	}

	public List<Producto> listar() {
		return productoRepository.findAll();
	}

	public Producto buscarPorId(Integer id) {
		return productoRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con ID " + id));
	}

	public List<Producto> buscarPorNombre(String texto) {
		return productoRepository.findByNombreContainingIgnoreCase(texto);
	}

	public List<Producto> buscarPorCategoria(Integer categoriaId) {
		return productoRepository.findByCategoriaId(categoriaId);
	}

	public List<Producto> stockBajo(int minimo) {
		return productoRepository.findByStockLessThanEqual(minimo);
	}

	public Producto agregar(Producto producto) {
		producto.setCategoria(resolverCategoria(producto.getCategoria()));
		return productoRepository.save(producto);
	}

	@Transactional
	public Producto actualizar(Integer id, Producto datos) {
		Producto producto = buscarPorId(id);
		producto.setNombre(datos.getNombre());
		producto.setDescripcion(datos.getDescripcion());
		producto.setPrecio(datos.getPrecio());
		producto.setStock(datos.getStock());
		producto.setImagenUrl(datos.getImagenUrl());
		producto.setCategoria(resolverCategoria(datos.getCategoria()));

		// Polimorfismo: si es bebida o comida, actualiza también su dato propio
		if (producto instanceof Bebida bebida && datos instanceof Bebida nueva) {
			bebida.setVolumenLitros(nueva.getVolumenLitros());
		} else if (producto instanceof Comida comida && datos instanceof Comida nueva) {
			comida.setFechaVencimiento(nueva.getFechaVencimiento());
		}
		return productoRepository.save(producto);
	}

	public void eliminar(Integer id) {
		productoRepository.delete(buscarPorId(id));
	}

	// En el JSON la categoría viene como {"id": 2}; acá se busca la real en la base
	private Categoria resolverCategoria(Categoria categoria) {
		if (categoria == null || categoria.getId() == null) {
			return null;
		}
		return categoriaRepository.findById(categoria.getId())
				.orElseThrow(() -> new RecursoNoEncontradoException(
						"No existe la categoría con ID " + categoria.getId()));
	}
}
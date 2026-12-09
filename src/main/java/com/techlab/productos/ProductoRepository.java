package com.techlab.productos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring genera el SQL a partir del nombre de cada método
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

	List<Producto> findByNombreContainingIgnoreCase(String nombre);

	List<Producto> findByStockLessThanEqual(int minimo);

	List<Producto> findByCategoriaId(Integer categoriaId);
}
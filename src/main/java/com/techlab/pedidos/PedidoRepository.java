package com.techlab.pedidos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

	List<Pedido> findByUsuarioIdOrderByFechaDesc(Integer usuarioId);
}
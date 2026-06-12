package com.bodega.sistema.repository;

import com.bodega.sistema.model.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FacturaRepository extends JpaRepository<Factura, Long> {
    Optional<Factura> findByPedidoId(Long pedidoId);
    Optional<Factura> findTopByOrderByIdDesc();
}
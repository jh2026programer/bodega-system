package com.bodega.sistema.repository;

import com.bodega.sistema.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByActivoTrue();
    List<Producto> findByStockLessThan(Integer stockMinimo);
    List<Producto> findByCategoriaId(Long categoriaId);
    List<Producto> findByProveedorId(Long proveedorId);
}
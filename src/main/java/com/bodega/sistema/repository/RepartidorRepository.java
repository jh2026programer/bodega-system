package com.bodega.sistema.repository;

import com.bodega.sistema.model.Repartidor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepartidorRepository extends JpaRepository<Repartidor, Long> {
    List<Repartidor> findByActivoTrue();
}
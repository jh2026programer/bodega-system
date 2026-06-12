package com.bodega.sistema.service;

import com.bodega.sistema.model.Repartidor;
import com.bodega.sistema.repository.RepartidorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class RepartidorService {
    
    @Autowired
    private RepartidorRepository repartidorRepository;
    
    public List<Repartidor> listarTodos() {
        return repartidorRepository.findAll();
    }
    
    public List<Repartidor> listarActivos() {
        return repartidorRepository.findByActivoTrue();
    }
    
    public Optional<Repartidor> buscarPorId(Long id) {
        return repartidorRepository.findById(id);
    }
    
    public Repartidor guardar(Repartidor repartidor) {
        return repartidorRepository.save(repartidor);
    }
    
    public void eliminar(Long id) {
        repartidorRepository.deleteById(id);
    }
    public void desactivar(Long id) {
        Optional<Repartidor> repartidor = repartidorRepository.findById(id);
        if (repartidor.isPresent()) {
            repartidor.get().setActivo(false);
            repartidorRepository.save(repartidor.get());
        }
    }
}
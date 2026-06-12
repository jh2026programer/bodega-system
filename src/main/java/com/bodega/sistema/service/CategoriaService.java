package com.bodega.sistema.service;

import com.bodega.sistema.model.Categoria;
import com.bodega.sistema.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CategoriaService {
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }
    
    public List<Categoria> listarActivas() {
        return categoriaRepository.findByActivoTrue();
    }
    
    public Optional<Categoria> buscarPorId(Long id) {
        return categoriaRepository.findById(id);
    }
    
    public Categoria guardar(Categoria categoria) {
        return categoriaRepository.save(categoria);
    }
    
    public void eliminar(Long id) {
        categoriaRepository.deleteById(id);
    }
    
    public void desactivar(Long id) {
        Optional<Categoria> categoria = categoriaRepository.findById(id);
        if (categoria.isPresent()) {
            categoria.get().setActivo(false);
            categoriaRepository.save(categoria.get());
        }
    }
}
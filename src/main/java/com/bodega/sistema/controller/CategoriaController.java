package com.bodega.sistema.controller;

import com.bodega.sistema.model.Categoria;
import com.bodega.sistema.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {
    
    @Autowired
    private CategoriaService categoriaService;
    
    @GetMapping
    public String listarCategorias(Model model) {
        model.addAttribute("activePage", "categorias");
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("categoria", new Categoria());
        return "categorias/lista";
    }
    
    @PostMapping("/guardar")
    public String guardarCategoria(@ModelAttribute Categoria categoria, RedirectAttributes redirectAttributes) {
        try {
            categoriaService.guardar(categoria);
            redirectAttributes.addFlashAttribute("successMsg", "Categoría guardada correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al guardar: " + e.getMessage());
        }
        return "redirect:/categorias";
    }
    
    @GetMapping("/editar/{id}")
    public String mostrarFormEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "categorias");
        try {
            Categoria categoria = categoriaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
            model.addAttribute("categoria", categoria);
            model.addAttribute("categorias", categoriaService.listarTodas());
            return "categorias/lista";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Categoría no encontrada");
            return "redirect:/categorias";
        }
    }
    
    @PostMapping("/eliminar/{id}")
    public String eliminarCategoria(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoriaService.desactivar(id);
            redirectAttributes.addFlashAttribute("successMsg", "Categoría desactivada correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al desactivar: " + e.getMessage());
        }
        return "redirect:/categorias";
    }
}
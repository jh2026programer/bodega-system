package com.bodega.sistema.controller;

import com.bodega.sistema.model.Repartidor;
import com.bodega.sistema.service.RepartidorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/repartidores")
public class RepartidorController {
    
    @Autowired
    private RepartidorService repartidorService;
    
    @GetMapping
    public String listarRepartidores(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("activePage", "repartidores");
        
        List<Repartidor> repartidores = repartidorService.listarTodos();
        
        if (q != null && !q.isEmpty()) {
            String searchLower = q.toLowerCase();
            repartidores = repartidores.stream()
                .filter(r -> r.getNombre().toLowerCase().contains(searchLower) ||
                             (r.getTelefono() != null && r.getTelefono().contains(searchLower)))
                .collect(Collectors.toList());
            model.addAttribute("searchQuery", q);
        }
        
        model.addAttribute("repartidores", repartidores);
        return "repartidores/lista";
    }
    
    @GetMapping("/nuevo")
    public String mostrarFormNuevo(Model model) {
        model.addAttribute("activePage", "repartidores");
        model.addAttribute("repartidor", new Repartidor());
        model.addAttribute("titulo", "Nuevo Repartidor");
        return "repartidores/formulario";
    }
    
    @PostMapping("/guardar")
    public String guardarRepartidor(@ModelAttribute Repartidor repartidor, RedirectAttributes redirectAttributes) {
        try {
            repartidorService.guardar(repartidor);
            redirectAttributes.addFlashAttribute("successMsg", "Repartidor guardado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al guardar: " + e.getMessage());
        }
        return "redirect:/repartidores";
    }
    
    @GetMapping("/editar/{id}")
    public String mostrarFormEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "repartidores");
        try {
            Repartidor repartidor = repartidorService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Repartidor no encontrado"));
            model.addAttribute("repartidor", repartidor);
            model.addAttribute("titulo", "Editar Repartidor");
            return "repartidores/formulario";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Repartidor no encontrado");
            return "redirect:/repartidores";
        }
    }
    
    @PostMapping("/eliminar/{id}")
    public String eliminarRepartidor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            repartidorService.desactivar(id);
            redirectAttributes.addFlashAttribute("successMsg", "Repartidor desactivado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al desactivar: " + e.getMessage());
        }
        return "redirect:/repartidores";
    }
}
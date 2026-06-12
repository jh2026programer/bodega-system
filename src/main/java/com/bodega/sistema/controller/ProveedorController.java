package com.bodega.sistema.controller;

import com.bodega.sistema.model.Proveedor;
import com.bodega.sistema.service.ProveedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/proveedores")
public class ProveedorController {
    
    @Autowired
    private ProveedorService proveedorService;
    
    @GetMapping
    public String listarProveedores(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("activePage", "proveedores");
        
        List<Proveedor> proveedores = proveedorService.listarTodos();
        
        if (q != null && !q.isEmpty()) {
            String searchLower = q.toLowerCase();
            proveedores = proveedores.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(searchLower) ||
                             (p.getContacto() != null && p.getContacto().toLowerCase().contains(searchLower)) ||
                             (p.getTelefono() != null && p.getTelefono().contains(searchLower)))
                .collect(Collectors.toList());
            model.addAttribute("searchQuery", q);
        }
        
        model.addAttribute("proveedores", proveedores);
        return "proveedores/lista";
    }
    
    @GetMapping("/nuevo")
    public String mostrarFormNuevo(Model model) {
        model.addAttribute("activePage", "proveedores");
        model.addAttribute("proveedor", new Proveedor());
        model.addAttribute("titulo", "Nuevo Proveedor");
        return "proveedores/formulario";
    }
    
    @PostMapping("/guardar")
    public String guardarProveedor(@ModelAttribute Proveedor proveedor, RedirectAttributes redirectAttributes) {
        try {
            proveedorService.guardar(proveedor);
            redirectAttributes.addFlashAttribute("successMsg", "Proveedor guardado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al guardar: " + e.getMessage());
        }
        return "redirect:/proveedores";
    }
    
    @GetMapping("/editar/{id}")
    public String mostrarFormEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "proveedores");
        try {
            Proveedor proveedor = proveedorService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
            model.addAttribute("proveedor", proveedor);
            model.addAttribute("titulo", "Editar Proveedor");
            return "proveedores/formulario";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Proveedor no encontrado");
            return "redirect:/proveedores";
        }
    }
    
    @PostMapping("/eliminar/{id}")
    public String eliminarProveedor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            proveedorService.desactivar(id);
            redirectAttributes.addFlashAttribute("successMsg", "Proveedor desactivado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al desactivar: " + e.getMessage());
        }
        return "redirect:/proveedores";
    }
}
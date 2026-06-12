package com.bodega.sistema.controller;

import com.bodega.sistema.model.Cliente;
import com.bodega.sistema.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/clientes")
public class ClienteController {
    
    @Autowired
    private ClienteService clienteService;
    
    @GetMapping
    public String listarClientes(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("activePage", "clientes");
        
        List<Cliente> clientes = clienteService.listarTodos();
        
        if (q != null && !q.isEmpty()) {
            String searchLower = q.toLowerCase();
            clientes = clientes.stream()
                .filter(c -> c.getNombre().toLowerCase().contains(searchLower) ||
                             (c.getRucCedula() != null && c.getRucCedula().contains(searchLower)) ||
                             (c.getTelefono() != null && c.getTelefono().contains(searchLower)))
                .collect(Collectors.toList());
            model.addAttribute("searchQuery", q);
        }
        
        model.addAttribute("clientes", clientes);
        return "clientes/lista";
    }
    
    @GetMapping("/nuevo")
    public String mostrarFormNuevo(Model model) {
        model.addAttribute("activePage", "clientes");
        model.addAttribute("cliente", new Cliente());
        model.addAttribute("titulo", "Nuevo Cliente");
        return "clientes/formulario";
    }
    
    @PostMapping("/guardar")
    public String guardarCliente(@ModelAttribute Cliente cliente, RedirectAttributes redirectAttributes) {
        try {
            clienteService.guardar(cliente);
            redirectAttributes.addFlashAttribute("successMsg", "Cliente guardado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al guardar: " + e.getMessage());
        }
        return "redirect:/clientes";
    }
    
    @GetMapping("/editar/{id}")
    public String mostrarFormEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "clientes");
        try {
            Cliente cliente = clienteService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
            model.addAttribute("cliente", cliente);
            model.addAttribute("titulo", "Editar Cliente");
            return "clientes/formulario";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Cliente no encontrado");
            return "redirect:/clientes";
        }
    }
    
    @PostMapping("/eliminar/{id}")
    public String eliminarCliente(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            // En lugar de eliminar, desactivamos (soft delete)
            clienteService.desactivar(id);
            redirectAttributes.addFlashAttribute("successMsg", "Cliente desactivado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al desactivar: " + e.getMessage());
        }
        return "redirect:/clientes";
    }
}
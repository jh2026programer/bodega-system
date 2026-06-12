package com.bodega.sistema.controller;

import com.bodega.sistema.model.Producto;
import com.bodega.sistema.service.CategoriaService;
import com.bodega.sistema.service.ProductoService;
import com.bodega.sistema.service.ProveedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/productos")
public class ProductoController {
    
    @Autowired
    private ProductoService productoService;
    
    @Autowired
    private CategoriaService categoriaService;
    
    @Autowired
    private ProveedorService proveedorService;
    
    @GetMapping
    public String listarProductos(@RequestParam(required = false) String q,
                                  @RequestParam(required = false) Long categoriaId,
                                  Model model) {
        model.addAttribute("activePage", "productos");
        
        List<Producto> productos = productoService.listarTodos();
        
        // Filtro por búsqueda
        if (q != null && !q.isEmpty()) {
            String searchLower = q.toLowerCase();
            productos = productos.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(searchLower) ||
                             p.getCodigo().toLowerCase().contains(searchLower))
                .collect(Collectors.toList());
            model.addAttribute("searchQuery", q);
        }
        
        // Filtro por categoría
        if (categoriaId != null && categoriaId > 0) {
            Long finalCategoriaId = categoriaId;
            productos = productos.stream()
                .filter(p -> p.getCategoria() != null && p.getCategoria().getId().equals(finalCategoriaId))
                .collect(Collectors.toList());
            model.addAttribute("categoriaId", categoriaId);
        }
        
        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categoriaService.listarActivas());
        return "productos/lista";
    }
    
    @GetMapping("/nuevo")
    public String mostrarFormNuevo(Model model) {
        model.addAttribute("activePage", "productos");
        model.addAttribute("producto", new Producto());
        model.addAttribute("categorias", categoriaService.listarActivas());
        model.addAttribute("proveedores", proveedorService.listarActivos());
        model.addAttribute("titulo", "Nuevo Producto");
        return "productos/formulario";
    }
    
    @PostMapping("/guardar")
    public String guardarProducto(@ModelAttribute Producto producto,
                                  @RequestParam(value = "categoriaId", required = false) Long categoriaId,
                                  @RequestParam(value = "proveedorId", required = false) Long proveedorId,
                                  RedirectAttributes redirectAttributes) {
        try {
            if (categoriaId != null && categoriaId > 0) {
                producto.setCategoria(categoriaService.buscarPorId(categoriaId).orElse(null));
            }
            if (proveedorId != null && proveedorId > 0) {
                producto.setProveedor(proveedorService.buscarPorId(proveedorId).orElse(null));
            }
            productoService.guardar(producto);
            redirectAttributes.addFlashAttribute("successMsg", "Producto guardado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al guardar: " + e.getMessage());
        }
        return "redirect:/productos";
    }
    
    @GetMapping("/editar/{id}")
    public String mostrarFormEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "productos");
        try {
            Producto producto = productoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
            model.addAttribute("producto", producto);
            model.addAttribute("categorias", categoriaService.listarActivas());
            model.addAttribute("proveedores", proveedorService.listarActivos());
            model.addAttribute("titulo", "Editar Producto");
            return "productos/formulario";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Producto no encontrado");
            return "redirect:/productos";
        }
    }
    
    @PostMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productoService.desactivar(id);
            redirectAttributes.addFlashAttribute("successMsg", "Producto desactivado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al desactivar: " + e.getMessage());
        }
        return "redirect:/productos";
    }
    
    @GetMapping("/stock-bajo")
    public String listarStockBajo(Model model) {
        model.addAttribute("activePage", "productos");
        model.addAttribute("productos", productoService.listarStockBajo());
        return "productos/stock-bajo";
    }
}
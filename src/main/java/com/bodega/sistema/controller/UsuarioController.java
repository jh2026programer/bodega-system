package com.bodega.sistema.controller;

import com.bodega.sistema.model.Rol;
import com.bodega.sistema.model.Usuario;
import com.bodega.sistema.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioController {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @GetMapping
    public String listarUsuarios(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("activePage", "usuarios");
        
        List<Usuario> usuarios = usuarioService.listarTodos();
        
        if (q != null && !q.isEmpty()) {
            String searchLower = q.toLowerCase();
            usuarios = usuarios.stream()
                .filter(u -> u.getNombre().toLowerCase().contains(searchLower) ||
                             u.getEmail().toLowerCase().contains(searchLower))
                .collect(Collectors.toList());
            model.addAttribute("searchQuery", q);
        }
        
        model.addAttribute("usuarios", usuarios);
        return "admin/usuarios";
    }
    
    @GetMapping("/nuevo")
    public String mostrarFormNuevo(Model model) {
        model.addAttribute("activePage", "usuarios");
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", Rol.values());
        return "admin/form-usuario";
    }
    
    @PostMapping("/guardar")
    public String guardarUsuario(@ModelAttribute Usuario usuario,
                                 @RequestParam(required = false) String passwordPlain,
                                 RedirectAttributes redirectAttributes) {
        try {
            // Si se proporcionó una nueva contraseña, la encriptamos
            if (passwordPlain != null && !passwordPlain.isEmpty()) {
                usuario.setPassword(new BCryptPasswordEncoder().encode(passwordPlain));
            } else if (usuario.getId() != null) {
                // Si es edición y no se proporcionó contraseña, mantenemos la existente
                Usuario existingUser = usuarioService.buscarPorId(usuario.getId()).orElse(null);
                if (existingUser != null) {
                    usuario.setPassword(existingUser.getPassword());
                }
            }
            
            if (usuario.getId() == null) {
                usuario.setFechaCreacion(LocalDateTime.now());
                usuario.setActivo(true);
            }
            
            usuarioService.guardar(usuario);
            redirectAttributes.addFlashAttribute("successMsg", "Usuario guardado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al guardar: " + e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
    
    @GetMapping("/editar/{id}")
    public String mostrarFormEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "usuarios");
        try {
            Usuario usuario = usuarioService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            model.addAttribute("usuario", usuario);
            model.addAttribute("roles", Rol.values());
            return "admin/form-usuario";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Usuario no encontrado");
            return "redirect:/admin/usuarios";
        }
    }
    
    @PostMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.eliminar(id);
            redirectAttributes.addFlashAttribute("successMsg", "Usuario eliminado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al eliminar: " + e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}
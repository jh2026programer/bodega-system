package com.bodega.sistema.controller;

import com.bodega.sistema.model.Rol;
import com.bodega.sistema.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }
    
    @GetMapping("/registro")
    public String registroForm() {
        return "registro";
    }
    
    @PostMapping("/registro")
    public String registrarUsuario(@RequestParam String email,
                                   @RequestParam String nombre,
                                   @RequestParam String password,
                                   Model model) {
        try {
            usuarioService.registrarUsuario(email, nombre, password, Rol.EMPLOYEE);
            return "redirect:/login?registro_exitoso";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "registro";
        }
    }
    
    // ELIMINA ESTE MÉTODO 👇
    // @GetMapping("/dashboard")
    // public String dashboard() {
    //     return "dashboard/inicio";
    // }
}
package com.bodega.sistema.config;

import com.bodega.sistema.model.Rol;
import com.bodega.sistema.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Override
    public void run(String... args) throws Exception {
        // Crear ADMIN si no existe
        if (!usuarioService.existeEmail("admin@bodega.com")) {
            usuarioService.registrarUsuario("admin@bodega.com", "Administrador", "admin123", Rol.ADMIN);
            System.out.println("✅ Usuario ADMIN creado: admin@bodega.com / admin123");
        }
        
        // Crear un empleado de ejemplo
        if (!usuarioService.existeEmail("empleado@bodega.com")) {
            usuarioService.registrarUsuario("empleado@bodega.com", "Empleado Prueba", "empleado123", Rol.EMPLOYEE);
            System.out.println("✅ Usuario EMPLOYEE creado: empleado@bodega.com / empleado123");
        }
    }
}
package com.minimarketx.service;

import com.minimarketx.model.*;
import com.minimarketx.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private RolRepository rolRepository;
    @Autowired private EmpleadoRepository empleadoRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // ===== Crear Roles si no existen (por nombre, no por count) =====
        asegurarRol("ADMIN",   "Administrador con acceso total");
        asegurarRol("CAJERO",  "Cajero del minimarket");
        asegurarRol("ALMACEN", "Encargado de almacen");

        // ===== Crear/restablecer usuario Admin =====
        Rol adminRol = rolRepository.findByNombre("ADMIN")
            .orElseThrow(() -> new RuntimeException("ERROR: Rol ADMIN no encontrado"));

        var optAdmin = empleadoRepository.findByUsuario("admin");
        if (optAdmin.isEmpty()) {
            // No existe → crearlo
            Empleado admin = new Empleado();
            admin.setRol(adminRol);
            admin.setNombre("Administrador");
            admin.setApellido("Sistema");
            admin.setCi("00000000");
            admin.setEmail("admin@minimarket.com");
            admin.setUsuario("admin");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setActivo(true);
            empleadoRepository.save(admin);
            imprimirAdminCreado("CREADO");
        } else {
            // Existe → verificar que la contraseña es BCrypt; si no, resetearla
            Empleado admin = optAdmin.get();
            String hash = admin.getPasswordHash();
            boolean esBcrypt = hash != null && hash.startsWith("$2");
            boolean estaActivo = Boolean.TRUE.equals(admin.getActivo());

            if (!esBcrypt || !estaActivo) {
                admin.setPasswordHash(passwordEncoder.encode("admin123"));
                admin.setActivo(true);
                admin.setRol(adminRol);
                empleadoRepository.save(admin);
                imprimirAdminCreado("RESTABLECIDO");
            } else {
                System.out.println(">> Admin OK. Usuario: admin / Contrasena: admin123");
            }
        }

        // ===== Categorías de ejemplo =====
        if (categoriaRepository.count() == 0) {
            crearCategoria("Bebidas",   "Gaseosas, jugos y agua");
            crearCategoria("Lacteos",   "Leche, yogur y queso");
            crearCategoria("Snacks",    "Papas fritas y galletas");
            crearCategoria("Limpieza",  "Productos de limpieza");
            crearCategoria("Abarrotes", "Arroz, azucar, aceite y mas");
            System.out.println(">> Categorias de ejemplo creadas");
        }
    }

    private void asegurarRol(String nombre, String descripcion) {
        if (rolRepository.findByNombre(nombre).isEmpty()) {
            Rol rol = new Rol();
            rol.setNombre(nombre);
            rol.setDescripcion(descripcion);
            rolRepository.save(rol);
            System.out.println(">> Rol creado: " + nombre);
        }
    }

    private void crearCategoria(String nombre, String descripcion) {
        Categoria cat = new Categoria();
        cat.setNombre(nombre);
        cat.setDescripcion(descripcion);
        categoriaRepository.save(cat);
    }

    private void imprimirAdminCreado(String accion) {
        System.out.println("==============================================");
        System.out.println("  ADMIN " + accion + " EXITOSAMENTE");
        System.out.println("  Usuario   : admin");
        System.out.println("  Contrasena: admin123");
        System.out.println("==============================================");
    }
}

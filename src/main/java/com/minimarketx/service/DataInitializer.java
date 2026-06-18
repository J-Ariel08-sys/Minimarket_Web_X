package com.minimarketx.service;

import com.minimarketx.model.*;
import com.minimarketx.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private RolRepository rolRepository;
    @Autowired private EmpleadoRepository empleadoRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    // Mapea nombres de roles legados al nombre estándar correcto
    private static final Map<String, String> ROL_LEGADO = Map.of(
        "Administrador", "ADMIN",    // rol antiguo sin empleados
        "GERENTE",       "ADMIN",    // gerente pasa a tener acceso admin
        "BODEGUERO",     "ALMACEN"   // bodeguero pasa a acceso almacen
    );

    @Override
    public void run(String... args) {

        // 1. Garantizar roles estándar
        asegurarRolExacto("ADMIN",   "Administrador con acceso total");
        asegurarRolExacto("CAJERO",  "Cajero del minimarket");
        asegurarRolExacto("ALMACEN", "Encargado de almacen");
        actualizarPermisosBase();

        Rol adminRol   = rolRepository.findByNombreExacto("ADMIN").orElseThrow();
        Rol cajeroRol  = rolRepository.findByNombreExacto("CAJERO").orElseThrow();
        Rol almacenRol = rolRepository.findByNombreExacto("ALMACEN").orElseThrow();

        // 2. Crear o restablecer usuario admin
        gestionarAdmin(adminRol);

        // 3. Migrar empleados con roles/contraseñas legacy
        migrarEmpleadosLegacy(adminRol, cajeroRol, almacenRol);

        // 4. Categorías de ejemplo si la tabla está vacía
        if (categoriaRepository.count() == 0) {
            crearCategoria("Bebidas",   "Gaseosas, jugos y agua");
            crearCategoria("Lacteos",   "Leche, yogur y queso");
            crearCategoria("Snacks",    "Papas fritas y galletas");
            crearCategoria("Limpieza",  "Productos de limpieza");
            crearCategoria("Abarrotes", "Arroz, azucar, aceite y mas");
            System.out.println(">> Categorias de ejemplo creadas");
        }
    }

    // ── Roles ────────────────────────────────────────────────────────────────

    private void asegurarRolExacto(String nombre, String descripcion) {
        if (rolRepository.findByNombreExacto(nombre).isEmpty()) {
            Rol rol = new Rol();
            rol.setNombre(nombre);
            rol.setDescripcion(descripcion);
            rolRepository.save(rol);
            System.out.println(">> Rol creado: " + nombre);
        }
    }

    private void actualizarPermisosBase() {
        rolRepository.findAll().forEach(rol -> {
            boolean changed = false;
            String nombre = rol.getNombre();

            if ("ADMIN".equals(nombre) || "Administrador".equals(nombre) || "GERENTE".equals(nombre)) {
                changed |= aplicarPermisos(rol, true, true, true, true, true, true, "ADMIN".equals(nombre));
            } else if ("CAJERO".equals(nombre)) {
                changed |= aplicarPermisos(rol, true, true, true, false, false, false, false);
            } else if ("ALMACEN".equals(nombre) || "BODEGUERO".equals(nombre)) {
                changed |= aplicarPermisos(rol, false, true, false, true, true, false, false);
            }

            if (changed) rolRepository.save(rol);
        });
    }

    private boolean aplicarPermisos(Rol rol, boolean ventas, boolean inventario, boolean clientes,
                                    boolean compras, boolean proveedores, boolean reportes,
                                    boolean empleados) {
        boolean changed = false;
        if (!Boolean.valueOf(ventas).equals(rol.getPermisoVentas())) {
            rol.setPermisoVentas(ventas);
            changed = true;
        }
        if (!Boolean.valueOf(inventario).equals(rol.getPermisoInventario())) {
            rol.setPermisoInventario(inventario);
            changed = true;
        }
        if (!Boolean.valueOf(clientes).equals(rol.getPermisoClientes())) {
            rol.setPermisoClientes(clientes);
            changed = true;
        }
        if (!Boolean.valueOf(compras).equals(rol.getPermisoCompras())) {
            rol.setPermisoCompras(compras);
            changed = true;
        }
        if (!Boolean.valueOf(proveedores).equals(rol.getPermisoProveedores())) {
            rol.setPermisoProveedores(proveedores);
            changed = true;
        }
        if (!Boolean.valueOf(reportes).equals(rol.getPermisoReportes())) {
            rol.setPermisoReportes(reportes);
            changed = true;
        }
        if (!Boolean.valueOf(empleados).equals(rol.getPermisoEmpleados())) {
            rol.setPermisoEmpleados(empleados);
            changed = true;
        }
        return changed;
    }

    // ── Admin ─────────────────────────────────────────────────────────────────

    private void gestionarAdmin(Rol adminRol) {
        var opt = empleadoRepository.findByUsuario("admin");
        if (opt.isEmpty()) {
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
            imprimirCredencial("ADMIN CREADO", "admin", "admin123");
        } else {
            Empleado admin = opt.get();
            boolean changed = false;
            if (!esBcrypt(admin.getPasswordHash())) {
                admin.setPasswordHash(passwordEncoder.encode("admin123"));
                changed = true;
            }
            if (!Boolean.TRUE.equals(admin.getActivo())) {
                admin.setActivo(true);
                changed = true;
            }
            if (!"ADMIN".equals(admin.getRol().getNombre())) {
                admin.setRol(adminRol);
                changed = true;
            }
            if (changed) {
                empleadoRepository.save(admin);
                imprimirCredencial("ADMIN RESTABLECIDO", "admin", "admin123");
            } else {
                System.out.println(">> Admin OK  |  usuario: admin  |  contrasena: admin123");
            }
        }
    }

    // ── Migración de empleados legacy ─────────────────────────────────────────

    private void migrarEmpleadosLegacy(Rol adminRol, Rol cajeroRol, Rol almacenRol) {
        List<Empleado> todos = empleadoRepository.findAll();
        boolean hayMigraciones = false;

        for (Empleado emp : todos) {
            if ("admin".equals(emp.getUsuario())) continue; // ya gestionado arriba

            Rol rolActual   = emp.getRol();
            Rol rolCorrecto = rolCorrectoParaLegado(rolActual, adminRol, cajeroRol, almacenRol);
            boolean changed = false;

            // Corregir rol si es legado
            if (!rolActual.getIdRol().equals(rolCorrecto.getIdRol())) {
                System.out.println(">> Corrigiendo rol de '" + emp.getUsuario() + "': "
                    + rolActual.getNombre() + " -> " + rolCorrecto.getNombre());
                emp.setRol(rolCorrecto);
                changed = true;
            }

            // Corregir contraseña si no es BCrypt
            String passDefault = emp.getUsuario() + "123";
            if (!esBcrypt(emp.getPasswordHash())) {
                emp.setPasswordHash(passwordEncoder.encode(passDefault));
                changed = true;
                if (!hayMigraciones) {
                    System.out.println("==============================================");
                    System.out.println("  CREDENCIALES DE EMPLEADOS MIGRADOS");
                    System.out.println("==============================================");
                    hayMigraciones = true;
                }
                System.out.printf("  %-12s | rol: %-8s | pass: %s%n",
                    emp.getUsuario(), rolCorrecto.getNombre(), passDefault);
            }

            if (changed) empleadoRepository.save(emp);
        }
        if (hayMigraciones) System.out.println("==============================================");
    }

    private Rol rolCorrectoParaLegado(Rol rol, Rol adminRol, Rol cajeroRol, Rol almacenRol) {
        String target = ROL_LEGADO.get(rol.getNombre());
        if (target == null) return rol; // ya es un rol estándar, dejarlo igual
        return switch (target) {
            case "ADMIN"   -> adminRol;
            case "CAJERO"  -> cajeroRol;
            case "ALMACEN" -> almacenRol;
            default        -> rol;
        };
    }

    // ── Utilidades ────────────────────────────────────────────────────────────

    private boolean esBcrypt(String hash) {
        return hash != null && hash.startsWith("$2");
    }

    private void crearCategoria(String nombre, String descripcion) {
        Categoria cat = new Categoria();
        cat.setNombre(nombre);
        cat.setDescripcion(descripcion);
        categoriaRepository.save(cat);
    }

    private void imprimirCredencial(String titulo, String usuario, String pass) {
        System.out.println("==============================================");
        System.out.println("  " + titulo);
        System.out.printf("  Usuario   : %s%n", usuario);
        System.out.printf("  Contrasena: %s%n", pass);
        System.out.println("==============================================");
    }
}

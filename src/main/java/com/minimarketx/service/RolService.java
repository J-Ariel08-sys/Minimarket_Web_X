package com.minimarketx.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minimarketx.model.Rol;
import com.minimarketx.repository.EmpleadoRepository;
import com.minimarketx.repository.RolRepository;

@Service
public class RolService {

    @Autowired private RolRepository rolRepository;
    @Autowired private EmpleadoRepository empleadoRepository;

    public List<Rol> listarTodos() {
        return rolRepository.findAll();
    }

    public Optional<Rol> buscarPorId(Integer id) {
        return rolRepository.findById(id);
    }

    public long contarEmpleados(Integer idRol) {
        return empleadoRepository.countByRol_IdRol(idRol);
    }

    @Transactional
    public Rol guardar(Rol rol) {
        // Normalizar nombre
        rol.setNombre(normalizarNombre(rol.getNombre()));
        
        // Validar que no se intente cambiar el nombre de un rol existente
        if (rol.getIdRol() != null) {
            Rol existente = rolRepository.findById(rol.getIdRol())
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
            if (!existente.getNombre().equals(rol.getNombre())) {
                throw new RuntimeException("No se puede cambiar el nombre de un rol existente");
            }
        }
        
        // Aplicar permisos automáticos según el rol
        normalizarPermisos(rol);
        
        return rolRepository.save(rol);
    }

    @Transactional
    public void eliminar(Integer idRol) {
        Rol rol = rolRepository.findById(idRol)
            .orElseThrow(() -> new RuntimeException("Rol no encontrado"));

        if ("ADMIN".equals(rol.getNombre())) {
            throw new RuntimeException("El rol ADMIN no se puede eliminar");
        }

        long empleadosAsignados = empleadoRepository.countByRol_IdRol(idRol);
        if (empleadosAsignados > 0) {
            throw new RuntimeException("No se puede eliminar un rol asignado a empleados");
        }

        rolRepository.delete(rol);
    }

    public static String normalizarNombre(String nombre) {
        if (nombre == null) return "";
        return nombre.trim()
            .replaceAll("\\s+", "_")
            .replaceAll("[^A-Za-z0-9_]", "")
            .toUpperCase(Locale.ROOT);
    }

    public void normalizarPermisos(Rol rol) {
        if ("ADMIN".equals(rol.getNombre())) {
            rol.setPermisoVentas(true);
            rol.setPermisoInventario(true);
            rol.setPermisoClientes(true);
            rol.setPermisoCompras(true);
            rol.setPermisoProveedores(true);
            rol.setPermisoReportes(true);
            rol.setPermisoEmpleados(true);
            return;
        }

        if ("CAJERO".equals(rol.getNombre())) {
            rol.setPermisoVentas(true);
            rol.setPermisoClientes(true);
            rol.setPermisoInventario(true);
        }

        if ("ALMACEN".equals(rol.getNombre())) {
            rol.setPermisoInventario(true);
            rol.setPermisoCompras(true);
            rol.setPermisoProveedores(true);
        }

        rol.setPermisoVentas(Boolean.TRUE.equals(rol.getPermisoVentas()));
        rol.setPermisoInventario(Boolean.TRUE.equals(rol.getPermisoInventario()));
        rol.setPermisoClientes(Boolean.TRUE.equals(rol.getPermisoClientes()));
        rol.setPermisoCompras(Boolean.TRUE.equals(rol.getPermisoCompras()));
        rol.setPermisoProveedores(Boolean.TRUE.equals(rol.getPermisoProveedores()));
        rol.setPermisoReportes(Boolean.TRUE.equals(rol.getPermisoReportes()));
        rol.setPermisoEmpleados(Boolean.TRUE.equals(rol.getPermisoEmpleados()));
    }
}

package com.minimarketx.service;

import com.minimarketx.model.Empleado;
import com.minimarketx.repository.EmpleadoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class EmpleadoDetailsService implements UserDetailsService {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Override
    public UserDetails loadUserByUsername(String usuario) throws UsernameNotFoundException {
        Empleado empleado = empleadoRepository.findByUsuario(usuario)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + usuario));

        if (!empleado.getActivo()) {
            throw new UsernameNotFoundException("Usuario inactivo: " + usuario);
        }

        var rol = empleado.getRol();
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + RolService.normalizarNombre(rol.getNombre())));

        if ("ADMIN".equals(RolService.normalizarNombre(rol.getNombre())) || rol.tienePermisoEmpleados()) {
            authorities.add(new SimpleGrantedAuthority("PERM_EMPLEADOS"));
        }
        if ("ADMIN".equals(RolService.normalizarNombre(rol.getNombre())) || rol.tienePermisoVentas()) {
            authorities.add(new SimpleGrantedAuthority("PERM_VENTAS"));
        }
        if ("ADMIN".equals(RolService.normalizarNombre(rol.getNombre())) || rol.tienePermisoInventario()) {
            authorities.add(new SimpleGrantedAuthority("PERM_INVENTARIO"));
        }
        if ("ADMIN".equals(RolService.normalizarNombre(rol.getNombre())) || rol.tienePermisoClientes()) {
            authorities.add(new SimpleGrantedAuthority("PERM_CLIENTES"));
        }
        if ("ADMIN".equals(RolService.normalizarNombre(rol.getNombre())) || rol.tienePermisoCompras()) {
            authorities.add(new SimpleGrantedAuthority("PERM_COMPRAS"));
        }
        if ("ADMIN".equals(RolService.normalizarNombre(rol.getNombre())) || rol.tienePermisoProveedores()) {
            authorities.add(new SimpleGrantedAuthority("PERM_PROVEEDORES"));
        }
        if ("ADMIN".equals(RolService.normalizarNombre(rol.getNombre())) || rol.tienePermisoReportes()) {
            authorities.add(new SimpleGrantedAuthority("PERM_REPORTES"));
        }

        return new User(
            empleado.getUsuario(),
            empleado.getPasswordHash(),
            authorities
        );
    }
}

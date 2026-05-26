package com.minimarketx.service;

import com.minimarketx.model.Empleado;
import com.minimarketx.repository.EmpleadoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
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

        // El rol en BD es "ADMIN", Spring Security requiere "ROLE_ADMIN"
        String rolNombre = "ROLE_" + empleado.getRol().getNombre();

        return new User(
            empleado.getUsuario(),
            empleado.getPasswordHash(),
            List.of(new SimpleGrantedAuthority(rolNombre))
        );
    }
}

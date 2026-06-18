package com.minimarketx.service;

import com.minimarketx.model.Empleado;
import com.minimarketx.repository.EmpleadoRepository;
import com.minimarketx.repository.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EmpleadoService {

    @Autowired private EmpleadoRepository empleadoRepository;
    @Autowired private RolRepository rolRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    public List<Empleado> listarTodos() {
        return empleadoRepository.findAll();
    }

    public Optional<Empleado> buscarPorId(Integer id) {
        return empleadoRepository.findById(id);
    }

    @Transactional
    public Empleado guardar(Empleado empleado, String passwordPlano) {
        empleado.setRol(rolRepository.findById(empleado.getRol().getIdRol())
            .orElseThrow(() -> new RuntimeException("Rol no encontrado")));

        if (empleado.getIdEmpleado() != null) {
            Empleado actual = empleadoRepository.findById(empleado.getIdEmpleado())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

            actual.setNombre(empleado.getNombre());
            actual.setApellido(empleado.getApellido());
            actual.setCi(empleado.getCi());
            actual.setEmail(empleado.getEmail());
            actual.setTelefono(empleado.getTelefono());
            actual.setUsuario(empleado.getUsuario());
            actual.setRol(empleado.getRol());
            actual.setActivo(Boolean.TRUE.equals(empleado.getActivo()));

            if (passwordPlano != null && !passwordPlano.isBlank()) {
                actual.setPasswordHash(passwordEncoder.encode(passwordPlano));
            }

            return empleadoRepository.save(actual);
        }

        if (passwordPlano == null || passwordPlano.isBlank()) {
            throw new RuntimeException("La contrasena es obligatoria para un empleado nuevo");
        }

        empleado.setActivo(Boolean.TRUE.equals(empleado.getActivo()));
        empleado.setPasswordHash(passwordEncoder.encode(passwordPlano));
        return empleadoRepository.save(empleado);
    }

    @Transactional
    public void eliminar(Integer id) {
        empleadoRepository.findById(id).ifPresent(empleado -> {
            empleado.setActivo(false);
            empleadoRepository.save(empleado);
        });
    }
}

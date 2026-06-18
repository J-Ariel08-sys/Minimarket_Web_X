package com.minimarketx.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minimarketx.model.Empleado;

public interface EmpleadoRepository extends JpaRepository<Empleado, Integer> {
    // Spring Security buscará al empleado por su nombre de usuario
    Optional<Empleado> findByUsuario(String usuario);

    long countByRol_IdRol(Integer idRol);
}

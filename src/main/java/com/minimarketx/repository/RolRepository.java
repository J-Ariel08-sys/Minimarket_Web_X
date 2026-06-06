package com.minimarketx.repository;

import com.minimarketx.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Integer> {

    Optional<Rol> findByNombre(String nombre);

    @Query(value = "SELECT * FROM roles WHERE BINARY nombre = :nombre LIMIT 1", nativeQuery = true)
    Optional<Rol> findByNombreExacto(@Param("nombre") String nombre);
}

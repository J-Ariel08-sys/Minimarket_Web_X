package com.minimarketx.repository;

import com.minimarketx.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByActivoTrueOrderByNombreAsc();

    List<Producto> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);

    // Productos con stock igual o menor al stock mínimo
    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.stock <= p.stockMinimo")
    List<Producto> findProductosStockBajo();

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.activo = true AND (p.stock IS NULL OR p.stock = 0)")
    long countAgotados();
}

package com.minimarketx.repository;

import com.minimarketx.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Integer> {

    List<Venta> findAllByOrderByFechaDesc();

    List<Venta> findByFechaBetweenOrderByFechaDesc(LocalDateTime inicio, LocalDateTime fin);

    // Total de ventas de hoy
    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Venta v WHERE v.fecha >= :inicio AND v.fecha <= :fin")
    BigDecimal sumTotalByFechaBetween(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    // Ventas agrupadas por día (para gráfico)
    @Query("SELECT DATE(v.fecha) as dia, SUM(v.total) as total FROM Venta v " +
           "WHERE v.fecha >= :inicio GROUP BY DATE(v.fecha) ORDER BY dia")
    List<Object[]> ventasPorDia(@Param("inicio") LocalDateTime inicio);

    // Top 5 productos más vendidos
    @Query("SELECT dv.producto.nombre, SUM(dv.cantidad) as total FROM DetalleVenta dv " +
           "GROUP BY dv.producto.nombre ORDER BY total DESC LIMIT 5")
    List<Object[]> topProductosVendidos();

    // Contar ventas de hoy
    @Query("SELECT COUNT(v) FROM Venta v WHERE v.fecha >= :inicio AND v.fecha <= :fin")
    Long countByFechaBetween(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}

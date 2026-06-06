package com.minimarketx.service;

import com.minimarketx.model.*;
import com.minimarketx.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VentaService {

    @Autowired private VentaRepository ventaRepository;
    @Autowired private ProductoRepository productoRepository;
    @Autowired private EmpleadoRepository empleadoRepository;
    @Autowired private ClienteRepository clienteRepository;

    public List<Venta> listarTodas() {
        return ventaRepository.findAllByOrderByFechaDesc();
    }

    public Optional<Venta> buscarPorId(Integer id) {
        return ventaRepository.findById(id);
    }

    /**
     * Registra una venta y descuenta stock automáticamente.
     * @param usuarioLogueado nombre de usuario del empleado en sesión
     * @param idCliente       puede ser null (cliente genérico)
     * @param metodoPago      EFECTIVO | TARJETA | TRANSFERENCIA
     * @param descuento       monto de descuento
     * @param idsProductos    array de IDs de productos
     * @param cantidades      array de cantidades correspondientes
     */
    @Transactional
    public Venta registrarVenta(String usuarioLogueado, Integer idCliente,
                                String metodoPago, BigDecimal descuento,
                                Integer[] idsProductos, Integer[] cantidades) {

        Empleado empleado = empleadoRepository.findByUsuario(usuarioLogueado)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

        Venta venta = new Venta();
        venta.setEmpleado(empleado);
        venta.setMetodoPago(metodoPago);
        venta.setDescuento(descuento != null ? descuento : BigDecimal.ZERO);
        venta.setFecha(LocalDateTime.now());

        if (idCliente != null) {
            clienteRepository.findById(idCliente).ifPresent(venta::setCliente);
        }

        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < idsProductos.length; i++) {
            final int idx = i;
            Producto producto = productoRepository.findById(idsProductos[i])
                .orElseThrow(() -> new RuntimeException("Producto no encontrado (ID: " + idsProductos[idx] + ")"));

            int cantidad = cantidades[i];
            // Null-safe: si stock es null, tratarlo como 0
            int stockActual = producto.getStock() != null ? producto.getStock() : 0;

            if (stockActual < cantidad) {
                throw new RuntimeException("Stock insuficiente para: " + producto.getNombre()
                    + " (disponible: " + stockActual + ", pedido: " + cantidad + ")");
            }

            BigDecimal precio = producto.getPrecioVenta() != null
                ? producto.getPrecioVenta() : BigDecimal.ZERO;

            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precio);
            BigDecimal subtotal = precio.multiply(new BigDecimal(cantidad));
            detalle.setSubtotal(subtotal);
            total = total.add(subtotal);

            venta.getDetalles().add(detalle);

            // Descontar stock automáticamente
            producto.setStock(stockActual - cantidad);
            productoRepository.save(producto);
        }

        venta.setTotal(total.subtract(venta.getDescuento()));
        return ventaRepository.save(venta);
    }

    // ===== Estadísticas para Dashboard =====
    public BigDecimal totalVentasHoy() {
        LocalDateTime inicio = LocalDate.now().atStartOfDay();
        LocalDateTime fin = inicio.plusDays(1);
        BigDecimal result = ventaRepository.sumTotalByFechaBetween(inicio, fin);
        return result != null ? result : BigDecimal.ZERO;
    }

    public long contarVentasHoy() {
        LocalDateTime inicio = LocalDate.now().atStartOfDay();
        LocalDateTime fin = inicio.plusDays(1);
        return ventaRepository.countByFechaBetween(inicio, fin);
    }

    public BigDecimal totalVentasMes() {
        LocalDateTime inicio = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime fin = LocalDate.now().plusDays(1).atStartOfDay();
        BigDecimal result = ventaRepository.sumTotalByFechaBetween(inicio, fin);
        return result != null ? result : BigDecimal.ZERO;
    }

    public List<Venta> ultimasVentas(int limit) {
        return ventaRepository.findAllByOrderByFechaDesc().stream().limit(limit).toList();
    }

    public List<Object[]> topProductos() {
        return ventaRepository.topProductosVendidos();
    }

    public List<Object[]> ventasPorDia30() {
        LocalDateTime inicio = LocalDate.now().minusDays(29).atStartOfDay();
        return ventaRepository.ventasPorDia(inicio);
    }
}

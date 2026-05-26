package com.minimarketx.service;

import com.minimarketx.model.*;
import com.minimarketx.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CompraService {

    @Autowired private CompraRepository compraRepository;
    @Autowired private ProductoRepository productoRepository;
    @Autowired private EmpleadoRepository empleadoRepository;
    @Autowired private ProveedorRepository proveedorRepository;

    public List<Compra> listarTodas() {
        return compraRepository.findAllByOrderByFechaDesc();
    }

    public Optional<Compra> buscarPorId(Integer id) {
        return compraRepository.findById(id);
    }

    /**
     * Registra una compra y suma stock automáticamente.
     */
    @Transactional
    public Compra registrarCompra(String usuarioLogueado, Integer idProveedor,
                                  String observaciones,
                                  Integer[] idsProductos, Integer[] cantidades,
                                  BigDecimal[] precios) {

        Empleado empleado = empleadoRepository.findByUsuario(usuarioLogueado)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

        Compra compra = new Compra();
        compra.setEmpleado(empleado);
        compra.setFecha(LocalDateTime.now());
        compra.setObservaciones(observaciones);

        if (idProveedor != null) {
            proveedorRepository.findById(idProveedor).ifPresent(compra::setProveedor);
        }

        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0; i < idsProductos.length; i++) {
            final int idx = i;
            Producto producto = productoRepository.findById(idsProductos[i])
                .orElseThrow(() -> new RuntimeException("Producto no encontrado (ID: " + idsProductos[idx] + ")"));

            int cantidad = cantidades[i];
            // Null-safe: si precios[i] es null usar 0
            BigDecimal precioUnit = (precios[i] != null) ? precios[i] : BigDecimal.ZERO;
            BigDecimal subtotal   = precioUnit.multiply(new BigDecimal(cantidad));

            DetalleCompra detalle = new DetalleCompra();
            detalle.setCompra(compra);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioUnit);
            detalle.setSubtotal(subtotal);
            total = total.add(subtotal);

            compra.getDetalles().add(detalle);

            // Sumar stock automáticamente (null-safe)
            int stockActual = producto.getStock() != null ? producto.getStock() : 0;
            producto.setStock(stockActual + cantidad);
            producto.setPrecioCompra(precioUnit);
            productoRepository.save(producto);
        }

        compra.setTotal(total);
        return compraRepository.save(compra);
    }
}

package com.minimarketx.controller;

import com.minimarketx.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class DashboardController {

    @Autowired private VentaService ventaService;
    @Autowired private ProductoService productoService;
    @Autowired private ClienteService clienteService;

    @GetMapping("/")
    public String raiz() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        BigDecimal ventasHoy = ventaService.totalVentasHoy();

        model.addAttribute("totalVentasHoy",     ventasHoy);
        model.addAttribute("cantVentasHoy",       ventaService.contarVentasHoy());
        model.addAttribute("totalVentasMes",      ventaService.totalVentasMes());
        model.addAttribute("totalProductos",      productoService.contarActivos());
        model.addAttribute("totalClientes",       clienteService.contar());
        model.addAttribute("stockBajo",           productoService.productosConStockBajo());
        model.addAttribute("productosAgotados",   productoService.contarAgotados());
        model.addAttribute("ultimasVentas",       ventaService.ultimasVentas(5));
        model.addAttribute("topProductos",        ventaService.topProductos());

        // Datos del gráfico de líneas (ventas por día, últimos 30 días)
        List<Object[]> ventas30 = ventaService.ventasPorDia30();
        model.addAttribute("chartLabels", ventas30.stream().map(r -> r[0].toString()).toList());
        model.addAttribute("chartValues", ventas30.stream().map(r -> r[1]).toList());

        // Meta diaria del cajero (Bs 2,000)
        double metaHoy = 2000.0;
        int progreso = (int) Math.min(100.0, ventasHoy.doubleValue() / metaHoy * 100);
        model.addAttribute("metaDiaProgress", progreso);
        model.addAttribute("metaDiaTotal",    new BigDecimal(metaHoy));

        return "dashboard/index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}

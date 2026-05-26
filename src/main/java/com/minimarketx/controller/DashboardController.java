package com.minimarketx.controller;

import com.minimarketx.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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
        model.addAttribute("totalVentasHoy",   ventaService.totalVentasHoy());
        model.addAttribute("cantVentasHoy",    ventaService.contarVentasHoy());
        model.addAttribute("totalProductos",   productoService.contarActivos());
        model.addAttribute("totalClientes",    clienteService.contar());
        model.addAttribute("stockBajo",        productoService.productosConStockBajo());
        return "dashboard/index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}

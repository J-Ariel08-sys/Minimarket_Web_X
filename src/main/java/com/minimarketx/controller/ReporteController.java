package com.minimarketx.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.minimarketx.repository.VentaRepository;
import com.minimarketx.service.ProductoService;
import com.minimarketx.service.ReporteService;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    @Autowired private ReporteService reporteService;
    @Autowired private ProductoService productoService;
    @Autowired private VentaRepository ventaRepository;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("stockBajo", productoService.productosConStockBajo());
        model.addAttribute("ultimasVentas", ventaRepository.findAllByOrderByFechaDesc()
            .stream().limit(10).toList());
        return "reportes/index";
    }

    @GetMapping("/api/ventas-dias")
    @ResponseBody
    public Map<String, Object> ventasDias() {
        return reporteService.ventasUltimosDias(14);
    }

    @GetMapping("/api/top-productos")
    @ResponseBody
    public Map<String, Object> topProductos() {
        return reporteService.topProductos();
    }
}

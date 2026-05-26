package com.minimarketx.controller;

import com.minimarketx.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

@Controller
@RequestMapping("/ventas")
public class VentaController {

    @Autowired private VentaService ventaService;
    @Autowired private ProductoService productoService;
    @Autowired private ClienteService clienteService;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("ventas", ventaService.listarTodas());
        return "ventas/lista";
    }

    @GetMapping("/nueva")
    public String nuevaVenta(Model model) {
        model.addAttribute("productos", productoService.listarActivos());
        model.addAttribute("clientes", clienteService.listarActivos());
        return "ventas/nueva";
    }

    @PostMapping("/registrar")
    public String registrar(
            Authentication auth,
            @RequestParam(required = false) Integer idCliente,
            @RequestParam String metodoPago,
            @RequestParam(defaultValue = "0") BigDecimal descuento,
            @RequestParam("idsProductos") Integer[] idsProductos,
            @RequestParam("cantidades") Integer[] cantidades,
            RedirectAttributes ra) {
        try {
            var venta = ventaService.registrarVenta(
                auth.getName(), idCliente, metodoPago, descuento,
                idsProductos, cantidades);
            ra.addFlashAttribute("exito", "Venta #" + venta.getIdVenta() + " registrada. Total: Bs " + venta.getTotal());
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/ventas/nueva";
        }
        return "redirect:/ventas";
    }

    @GetMapping("/detalle/{id}")
    public String detalle(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return ventaService.buscarPorId(id).map(v -> {
            model.addAttribute("venta", v);
            return "ventas/detalle";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Venta no encontrada");
            return "redirect:/ventas";
        });
    }
}

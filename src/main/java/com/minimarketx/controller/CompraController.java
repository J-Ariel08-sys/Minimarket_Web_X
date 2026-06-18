package com.minimarketx.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.minimarketx.service.CompraService;
import com.minimarketx.service.ProductoService;
import com.minimarketx.service.ProveedorService;

@Controller
@RequestMapping("/compras")
public class CompraController {

    @Autowired private CompraService compraService;
    @Autowired private ProductoService productoService;
    @Autowired private ProveedorService proveedorService;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("compras", compraService.listarTodas());
        return "compras/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("productos", productoService.listarActivos());
        model.addAttribute("proveedores", proveedorService.listarActivos());
        return "compras/nueva";
    }

    @PostMapping("/registrar")
    public String registrar(
            Authentication auth,
            @RequestParam(required = false) Integer idProveedor,
            @RequestParam(required = false) String observaciones,
            @RequestParam Integer[] idsProductos,
            @RequestParam Integer[] cantidades,
            @RequestParam BigDecimal[] precios,
            RedirectAttributes ra) {
        try {
            var compra = compraService.registrarCompra(
                auth.getName(), idProveedor, observaciones,
                idsProductos, cantidades, precios);
            ra.addFlashAttribute("exito", "Compra #" + compra.getIdCompra() + " registrada. Total: Bs " + compra.getTotal());
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/compras/nueva";
        }
        return "redirect:/compras";
    }

    @GetMapping("/detalle/{id}")
    public String detalle(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return compraService.buscarPorId(id).map(c -> {
            model.addAttribute("compra", c);
            return "compras/detalle";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Compra no encontrada");
            return "redirect:/compras";
        });
    }
}

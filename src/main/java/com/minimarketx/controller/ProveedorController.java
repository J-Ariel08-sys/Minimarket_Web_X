package com.minimarketx.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.minimarketx.model.Proveedor;
import com.minimarketx.service.ProveedorService;

@Controller
@RequestMapping("/proveedores")
public class ProveedorController {

    @Autowired private ProveedorService proveedorService;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("proveedores", proveedorService.listarTodos());
        return "proveedores/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("proveedor", new Proveedor());
        return "proveedores/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return proveedorService.buscarPorId(id).map(p -> {
            model.addAttribute("proveedor", p);
            return "proveedores/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Proveedor no encontrado");
            return "redirect:/proveedores";
        });
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Proveedor proveedor, RedirectAttributes ra) {
        proveedorService.guardar(proveedor);
        ra.addFlashAttribute("exito", "Proveedor guardado correctamente");
        return "redirect:/proveedores";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        proveedorService.eliminar(id);
        ra.addFlashAttribute("exito", "Proveedor desactivado");
        return "redirect:/proveedores";
    }
}

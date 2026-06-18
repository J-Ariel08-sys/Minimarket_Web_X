package com.minimarketx.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.minimarketx.model.Producto;
import com.minimarketx.service.CategoriaService;
import com.minimarketx.service.ProductoService;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    @Autowired private ProductoService productoService;
    @Autowired private CategoriaService categoriaService;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("productos", productoService.listarTodos());
        return "productos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "productos/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return productoService.buscarPorId(id).map(p -> {
            model.addAttribute("producto", p);
            model.addAttribute("categorias", categoriaService.listarTodas());
            return "productos/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Producto no encontrado");
            return "redirect:/productos";
        });
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Producto producto, RedirectAttributes ra) {
        productoService.guardar(producto);
        ra.addFlashAttribute("exito", "Producto guardado correctamente");
        return "redirect:/productos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        productoService.eliminar(id);
        ra.addFlashAttribute("exito", "Producto desactivado");
        return "redirect:/productos";
    }

    /** API para buscar productos desde el POS de ventas */
    @GetMapping("/buscar")
    @ResponseBody
    public Object buscar(@RequestParam String q) {
        return productoService.buscarPorNombre(q);
    }
}

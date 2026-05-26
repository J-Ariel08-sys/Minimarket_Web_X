package com.minimarketx.controller;

import com.minimarketx.model.Categoria;
import com.minimarketx.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    @Autowired private CategoriaService categoriaService;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "categorias/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("categoria", new Categoria());
        return "categorias/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return categoriaService.buscarPorId(id).map(c -> {
            model.addAttribute("categoria", c);
            return "categorias/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Categoria no encontrada");
            return "redirect:/categorias";
        });
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Categoria categoria, RedirectAttributes ra) {
        categoriaService.guardar(categoria);
        ra.addFlashAttribute("exito", "Categoria guardada correctamente");
        return "redirect:/categorias";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            categoriaService.eliminar(id);
            ra.addFlashAttribute("exito", "Categoria eliminada");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "No se puede eliminar: tiene productos asociados");
        }
        return "redirect:/categorias";
    }
}

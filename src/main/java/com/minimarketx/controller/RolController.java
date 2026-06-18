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

import com.minimarketx.model.Rol;
import com.minimarketx.service.RolService;

@Controller
@RequestMapping("/roles")
public class RolController {

    @Autowired private RolService rolService;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("roles", rolService.listarTodos());
        return "roles/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("rol", new Rol());
        return "roles/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return rolService.buscarPorId(id).map(rol -> {
            model.addAttribute("rol", rol);
            return "roles/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Rol no encontrado");
            return "redirect:/roles";
        });
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Rol rol, RedirectAttributes ra) {
        try {
            rolService.guardar(rol);
            ra.addFlashAttribute("exito", "Rol guardado correctamente");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/roles";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            rolService.eliminar(id);
            ra.addFlashAttribute("exito", "Rol eliminado correctamente");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/roles";
    }
}

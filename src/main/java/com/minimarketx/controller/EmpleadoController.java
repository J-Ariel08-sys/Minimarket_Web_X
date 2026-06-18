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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.minimarketx.model.Empleado;
import com.minimarketx.service.EmpleadoService;
import com.minimarketx.service.RolService;

@Controller
@RequestMapping("/empleados")
public class EmpleadoController {

    @Autowired private EmpleadoService empleadoService;
    @Autowired private RolService rolService;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("empleados", empleadoService.listarTodos());
        return "empleados/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("empleado", new Empleado());
        model.addAttribute("roles", rolService.listarTodos());
        return "empleados/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return empleadoService.buscarPorId(id).map(empleado -> {
            model.addAttribute("empleado", empleado);
            model.addAttribute("roles", rolService.listarTodos());
            return "empleados/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Empleado no encontrado");
            return "redirect:/empleados";
        });
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Empleado empleado,
                          @RequestParam(required = false) String password,
                          RedirectAttributes ra) {
        try {
            empleadoService.guardar(empleado, password);
            ra.addFlashAttribute("exito", "Empleado guardado correctamente");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/empleados";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        empleadoService.eliminar(id);
        ra.addFlashAttribute("exito", "Empleado desactivado correctamente");
        return "redirect:/empleados";
    }
}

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

import com.minimarketx.model.Cliente;
import com.minimarketx.service.ClienteService;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired private ClienteService clienteService;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("clientes", clienteService.listarActivos());
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "clientes/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return clienteService.buscarPorId(id).map(c -> {
            model.addAttribute("cliente", c);
            return "clientes/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Cliente no encontrado");
            return "redirect:/clientes";
        });
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Cliente cliente, RedirectAttributes ra) {
        clienteService.guardar(cliente);
        ra.addFlashAttribute("exito", "Cliente guardado correctamente");
        return "redirect:/clientes";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        clienteService.eliminar(id);
        ra.addFlashAttribute("exito", "Cliente desactivado");
        return "redirect:/clientes";
    }

    /** API para buscar clientes desde el POS */
    @GetMapping("/buscar")
    @ResponseBody
    public Object buscar(@RequestParam String q) {
        return clienteService.buscar(q);
    }
}

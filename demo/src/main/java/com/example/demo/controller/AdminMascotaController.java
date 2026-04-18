package com.example.demo.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.Mascota;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.MascotaService;

@Controller
@RequestMapping("/admin/mascotas")
public class AdminMascotaController {

    @Autowired
    private MascotaService mascotaService;
    
    @Autowired
    private UsuarioRepository usuarioRepository; 

    @GetMapping("")
    public String listar(Model model) {
        model.addAttribute("listaMascotas", mascotaService.listar());
        return "admin/mascotas-lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("mascota", new Mascota());
        model.addAttribute("listaClientes", usuarioRepository.findByRol("CLIENTE"));
        return "admin/mascotas-form";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Optional<Mascota> mascota = mascotaService.obtenerPorId(id);
        mascota.ifPresent(m -> model.addAttribute("mascota", m));
        model.addAttribute("listaClientes", usuarioRepository.findByRol("CLIENTE"));
        return "admin/mascotas-form";
    }

@   PostMapping("/guardar")
    public String guardar(@ModelAttribute Mascota mascota) {
    // Si el admin no eligió estado (o viene nulo), forzar activo
    if (mascota.getEstado() == null) {
        mascota.setEstado("ACTIVO");
    }
    mascotaService.guardar(mascota);
    return "redirect:/admin/mascotas";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        mascotaService.eliminar(id);
        return "redirect:/admin/mascotas";
    }
}
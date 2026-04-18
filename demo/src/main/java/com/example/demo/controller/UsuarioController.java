package com.example.demo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.Cita;
import com.example.demo.model.Mascota;
import com.example.demo.model.Usuario;
import com.example.demo.repository.CitaRepository;
import com.example.demo.repository.MascotaRepository;
import com.example.demo.repository.UsuarioRepository;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioController {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private MascotaRepository mascotaRepository; // Necesario
    @Autowired private CitaRepository citaRepository;       // Necesario

    @GetMapping("")
    public String listar(Model model) {
        model.addAttribute("listaUsuarios", usuarioRepository.findAll());
        return "admin/usuarios-lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "admin/usuarios-form";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Integer id, Model model) {
        Optional<Usuario> usuario = usuarioRepository.findById(id);
        usuario.ifPresent(u -> model.addAttribute("usuario", u));
        return "admin/usuarios-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Usuario usuario) {
        
        // Lógica para no sobreescribir el pass si viene vacío
        if (usuario.getId() != null && (usuario.getPassword() == null || usuario.getPassword().isEmpty())) {
            usuarioRepository.findById(usuario.getId()).ifPresent(usuarioExistente -> {
                usuario.setPassword(usuarioExistente.getPassword());
            });
        } else {
            // Si es nuevo o cambió el pass, hashear
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }

        usuarioRepository.save(usuario);
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id) {
        
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);
        
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            
            // 1. Buscamos todas las mascotas de este usuario
            List<Mascota> mascotas = mascotaRepository.findByPropietario(usuario);
            
            for (Mascota mascota : mascotas) {
                // 2. Para cada mascota, borramos sus citas primero
                List<Cita> citas = citaRepository.findAllByMascota(mascota);
                citaRepository.deleteAll(citas);
                
                // 3. Borramos la mascota
                mascotaRepository.delete(mascota);
            }
            
            // 4. Finalmente, borramos al usuario
            usuarioRepository.delete(usuario);
        }
        
        return "redirect:/admin/usuarios";
    }
}
package com.example.demo.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.Cita;
import com.example.demo.model.Mascota;
import com.example.demo.model.Usuario;
import com.example.demo.repository.CitaRepository;
import com.example.demo.repository.MascotaRepository;
import com.example.demo.repository.UsuarioRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/client")
public class ClientController {

    @Autowired
    private MascotaRepository mascotaRepository;
    @Autowired
    private CitaRepository citaRepository;
    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/dashboard")
    public String showClientDashboard(Model model, HttpSession session) {
        
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        
        List<Mascota> misMascotas = mascotaRepository.findByPropietario(usuarioLogueado);
        
        model.addAttribute("misMascotas", misMascotas);

        List<Cita> misCitas = citaRepository.findCitasPendientesPorMascotas(misMascotas);

        model.addAttribute("misCitasPendientes", misCitas);

        model.addAttribute("mascotaNueva", new Mascota());

    
        return "client/dashboard";
    }

    // ... 
    @GetMapping("/perfil")
    public String verPerfil(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        model.addAttribute("usuario", usuario);
        return "client/perfil";
    }

    @PostMapping("/perfil/guardar")
    public String guardarPerfil(@ModelAttribute Usuario usuarioForm, HttpSession session) {
        Usuario usuarioSesion = (Usuario) session.getAttribute("usuarioLogueado");
        
        // Actualizamos solo los campos permitidos
        usuarioSesion.setNombre(usuarioForm.getNombre());
        usuarioSesion.setDni(usuarioForm.getDni());
        usuarioSesion.setTelefono(usuarioForm.getTelefono());
        usuarioSesion.setDireccion(usuarioForm.getDireccion());
        
        // Guardamos en BD
        usuarioRepository.save(usuarioSesion);
        
        return "redirect:/client/dashboard";
    }

}
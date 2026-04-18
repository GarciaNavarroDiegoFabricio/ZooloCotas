package com.example.demo.controller;


import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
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

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/client/mascotas")
public class ClientMascotaController {

    @Autowired
    private MascotaRepository mascotaRepository;
    @Autowired private CitaRepository citaRepository;

    @PostMapping("/guardar")
    public String guardarMascota(@ModelAttribute Mascota mascota, HttpSession session) {
    Usuario propietario = (Usuario) session.getAttribute("usuarioLogueado");
    mascota.setPropietario(propietario);
    
    if (mascota.getId() == null || mascota.getEstado() == null) {
        mascota.setEstado("ACTIVO");
    }
    // ------------------------------
    
    mascotaRepository.save(mascota);
    return "redirect:/client/dashboard";
}
    
    @GetMapping("/{idMascota}/historial")
    public String verHistorial(@PathVariable Long idMascota, Model model, HttpSession session) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        Optional<Mascota> mascotaOpt = mascotaRepository.findById(idMascota);

        if (mascotaOpt.isEmpty() || !mascotaOpt.get().getPropietario().getId().equals(usuario.getId())) {
            return "redirect:/client/dashboard"; // No es su mascota
        }

        Mascota mascota = mascotaOpt.get();

        List<Cita> historial = citaRepository.findCitasCompletadasPorMascota(mascota);

        model.addAttribute("mascota", mascota);
        model.addAttribute("historial", historial);

        return "client/historial-mascota";
    }
}
package com.example.demo.controller;


import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.Cita;
import com.example.demo.model.Medico;
import com.example.demo.model.Usuario;
import com.example.demo.repository.CitaRepository;
import com.example.demo.repository.MascotaRepository;
import com.example.demo.repository.MedicoRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/client/citas")
public class CitaController {

    @Autowired
    private CitaRepository citaRepository;
    @Autowired
    private MedicoRepository medicoRepository;
    @Autowired
    private MascotaRepository mascotaRepository;
    

@GetMapping("/agendar")
    public String mostrarFormularioCita(Model model, HttpSession session) {
        
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        
        model.addAttribute("cita", new Cita());

        List<Medico> todosLosMedicos = medicoRepository.findAll();
        List<Medico> medicosActivos = todosLosMedicos.stream()
                .filter(medico -> "ACTIVO".equals(medico.getEstado()))
                .collect(Collectors.toList());

        model.addAttribute("listaMedicos", medicosActivos);         
        model.addAttribute("listaMisMascotas", mascotaRepository.findByPropietario(usuario));
    
        return "client/cita-form";
    }
    

    @PostMapping("/guardar")
    public String guardarCita(@ModelAttribute Cita cita) {
        cita.setEstado("PENDIENTE");
        citaRepository.save(cita);
        
        return "redirect:/client/dashboard"; 
    }

    @GetMapping("/cancelar/{id}")
    public String cancelarCita(@PathVariable Long id, HttpSession session) {

        Optional<Cita> citaOpt = citaRepository.findById(id);
        if (citaOpt.isEmpty()) {
            return "redirect:/client/dashboard"; // Cita no existe
        }

        Cita cita = citaOpt.get();
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        if (!cita.getMascota().getPropietario().getId().equals(usuario.getId())) {
            return "redirect:/client/dashboard";
        }

        cita.setEstado("CANCELADA");
        citaRepository.save(cita);

        return "redirect:/client/dashboard";
    }
}

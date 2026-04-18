package com.example.demo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder; // IMPORTANTE
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.Cita;
import com.example.demo.model.Medico;
import com.example.demo.model.Usuario; // IMPORTANTE
import com.example.demo.repository.CitaRepository;
import com.example.demo.repository.MedicoRepository;
import com.example.demo.repository.UsuarioRepository; // IMPORTANTE

@Controller
@RequestMapping("/admin/medicos")
public class MedicoController {

    @Autowired
    private MedicoRepository medicoRepository;
    
    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("")
    public String listar(Model model) {
        model.addAttribute("listaMedicos", medicoRepository.findAll());
        return "admin/medicos-lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("medico", new Medico());
        return "admin/medicos-form";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Integer id, Model model) {
        Optional<Medico> medico = medicoRepository.findById(id);
        medico.ifPresent(m -> model.addAttribute("medico", m));
        return "admin/medicos-form";
    }

    // --- MÉTODO GUARDAR CON CREACIÓN AUTOMÁTICA DE USUARIO ---
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Medico medico) {
        
        // 1. Guardamos el perfil del médico
        medicoRepository.save(medico);

        // 2. Lógica Automática
        if (medico.getEmail() != null && !medico.getEmail().isEmpty()) {
            
            // Usamos el email como username para verificar
            Usuario usuarioExistente = usuarioRepository.findByUsername(medico.getEmail());
            
            if (usuarioExistente == null) {
                // Si no existe, se crea la cuenta de acceso automáticamente
                Usuario nuevoUsuario = new Usuario();
                
                nuevoUsuario.setNombre(medico.getNombre());
                nuevoUsuario.setUsername(medico.getEmail()); // El usuario será el email
                nuevoUsuario.setPassword(passwordEncoder.encode("123456")); // Contraseña predefinida
                nuevoUsuario.setRol("MEDICO");
                
                // Datos adicionales del perfil de usuario
                nuevoUsuario.setEmail(medico.getEmail());
                nuevoUsuario.setTelefono(medico.getTelefono());
                
                // Se le coloca un DNI temporal
                nuevoUsuario.setDni("MED-" + medico.getId()); 
                
                usuarioRepository.save(nuevoUsuario);
                System.out.println(">>> Usuario Automático Creado para: " + medico.getNombre());
            }
        }
        
        return "redirect:/admin/medicos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id) {
        Optional<Medico> medicoOpt = medicoRepository.findById(id);
        if (medicoOpt.isPresent()) {
            Medico medico = medicoOpt.get();
            // Borrado Permanente
            List<Cita> citas = citaRepository.findAllByMedico(medico);
            citaRepository.deleteAll(citas);
            medicoRepository.delete(medico);
        }
        return "redirect:/admin/medicos";
    }
}
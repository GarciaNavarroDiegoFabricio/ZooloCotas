package com.example.demo.controller;

import java.io.IOException;
import java.util.ArrayList;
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
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.model.Cita;
import com.example.demo.model.Mascota;
import com.example.demo.model.Medico;
import com.example.demo.model.Usuario;
import com.example.demo.repository.CitaRepository;
import com.example.demo.repository.MascotaRepository;
import com.example.demo.repository.MedicoRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.PdfService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/medico") // Rutas protegidas para el médico
public class VetController {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private MascotaRepository mascotaRepository;
    @Autowired private CitaRepository citaRepository;
    @Autowired private MedicoRepository medicoRepository;
    @Autowired private PdfService pdfService;

    // --- 1. DASHBOARD ---
    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        // 1. Obtenemos el usuario logueado
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        
        if (usuarioLogueado == null) {
            return "redirect:/login";
        }

        // 2. Buscamos el perfil de Médico usando el email del usuario
        Medico perfilMedico = medicoRepository.findByEmail(usuarioLogueado.getEmail());
        
        List<Cita> citasPendientes;
        
        if (perfilMedico != null) {
            // Si encontramos el perfil, se buscan solo las citas de este médico
            citasPendientes = citaRepository.findAllByMedico(perfilMedico);
        } else {
            // Si no está vinculado, lista vacía para evitar errores
            citasPendientes = new ArrayList<>();
        }

        model.addAttribute("citasPendientes", citasPendientes);
        return "medico/dashboard";
    }

    // --- 2. BUSCAR CLIENTE POR DNI ---
    @GetMapping("/buscar-cliente")
    public String buscarCliente(@RequestParam("dni") String dni, Model model, HttpSession session) {
        
        Usuario cliente = usuarioRepository.findByDni(dni);

        if (cliente != null) {
            model.addAttribute("clienteEncontrado", cliente);
            List<Mascota> mascotas = mascotaRepository.findByPropietarioAndEstado(cliente, "ACTIVO");
            model.addAttribute("mascotasCliente", mascotas);
        } else {
            model.addAttribute("error", "No se encontró ningún cliente con el DNI: " + dni);
        }

        // B. RECUPERAR LA AGENDA (LO QUE FALTABA)
        Usuario usuarioLogueado = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuarioLogueado != null) {
            Medico perfilMedico = medicoRepository.findByEmail(usuarioLogueado.getEmail());
            List<Cita> citasPendientes;
            
            if (perfilMedico != null) {
                citasPendientes = citaRepository.findAllByMedico(perfilMedico);
            } else {
                citasPendientes = new ArrayList<>();
            }
            model.addAttribute("citasPendientes", citasPendientes);
        }

        return "medico/dashboard"; 
    }
    
    // --- 3. VER HISTORIAL ---
// ...
    
    @GetMapping("/historial/{idMascota}")
    public String verHistorial(@PathVariable Long idMascota, Model model) {
        
        // 1. Buscamos la mascota para mostrar su nombre en el título
        Optional<Mascota> mascotaOpt = mascotaRepository.findById(idMascota);
        
        if (mascotaOpt.isPresent()) {
            Mascota mascota = mascotaOpt.get();
            
            // 2. Buscamos SU historial clínico
            List<Cita> historial = citaRepository.findHistorialPorMascota(idMascota);
            
            model.addAttribute("mascota", mascota);
            model.addAttribute("historial", historial);
            
            return "medico/historial"; // Vamos a crear esta vista ahora
        }
        
        return "redirect:/medico/dashboard";
    }

    // --- 4. ATENDER CITA ---
    @GetMapping("/atender/{id}")
    public String mostrarFormularioAtencion(@PathVariable Long id, Model model) {
        Optional<Cita> citaOpt = citaRepository.findById(id);
        if (citaOpt.isPresent()) {
            model.addAttribute("cita", citaOpt.get());
            return "medico/attention-form";
        }
        return "redirect:/medico/dashboard";
    }

    // --- 5. FINALIZAR CONSULTA ---
    @PostMapping("/finalizar-consulta")
    public String finalizarConsulta(@ModelAttribute Cita citaForm) {
        Optional<Cita> citaOriginalOpt = citaRepository.findById(citaForm.getId());
        
        if (citaOriginalOpt.isPresent()) {
            Cita citaUpdate = citaOriginalOpt.get();
            
            // Actualizamos datos médicos
            citaUpdate.setAnamnesis(citaForm.getAnamnesis());
            citaUpdate.setDiagnostico(citaForm.getDiagnostico());
            citaUpdate.setTratamiento(citaForm.getTratamiento());
            citaUpdate.setObservaciones(citaForm.getObservaciones());
            
            // Cambiamos estado
            citaUpdate.setEstado("FINALIZADA");
            
            citaRepository.save(citaUpdate);
        }
        
        return "redirect:/medico/dashboard";
    }

    // --- 6. GENERAR PDF ---
    @GetMapping("/pdf/{id}")
    public void generarPdf(@PathVariable Long id, HttpServletResponse response) throws IOException {
        Optional<Cita> citaOpt = citaRepository.findById(id);
        
        if (citaOpt.isPresent()) {
            Cita cita = citaOpt.get();
            
            response.setContentType("application/pdf");
            String headerKey = "Content-Disposition";
            String headerValue = "attachment; filename=receta_" + cita.getId() + ".pdf";
            response.setHeader(headerKey, headerValue);
            
            pdfService.exportarReceta(response, cita);
        }
    }
}
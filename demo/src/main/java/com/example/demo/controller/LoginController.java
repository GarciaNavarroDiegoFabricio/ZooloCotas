package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

@Controller
public class LoginController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 1. Muestra la pantalla de Login
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    // 2. Muestra el formulario de Registro
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "register";
    }

    // 3. Procesa el Registro Manualmente
    @PostMapping("/register")
    public String processRegister(@ModelAttribute Usuario usuario, RedirectAttributes redirectAttributes) {
        
        if (usuarioRepository.findByUsername(usuario.getUsername()) != null) {
            redirectAttributes.addFlashAttribute("error", "El nombre de usuario ya existe.");
            return "redirect:/register";
        }
        
        // Hasheamos la contraseña
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        
        // Asignamos rol por defecto
        usuario.setRol("CLIENTE"); 
        
        usuarioRepository.save(usuario);
        
        redirectAttributes.addFlashAttribute("exito", "¡Registro exitoso! Por favor, inicia sesión.");
        return "redirect:/login";
    }

}
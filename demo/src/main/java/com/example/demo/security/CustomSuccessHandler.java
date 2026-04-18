package com.example.demo.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class CustomSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        
        String username = authentication.getName();
        Usuario usuario = usuarioRepository.findByUsername(username);
        
        HttpSession session = request.getSession();
        session.setAttribute("usuarioLogueado", usuario);

        // Redirigir según rol
        String rol = usuario.getRol();
        if ("ADMIN".equals(rol)) {
            response.sendRedirect("/admin/dashboard");
        } else if ("MEDICO".equals(rol)) {
            response.sendRedirect("/medico/dashboard");
        } else {
            response.sendRedirect("/client/dashboard");
        }
    }
}
package com.streamfind.streamfind.controller;

import jakarta.servlet.http.HttpSession;
import com.streamfind.streamfind.model.LoginRequest;
import com.streamfind.streamfind.model.Usuario;
import com.streamfind.streamfind.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Optional;

@Controller
public class LoginController {

    private final UsuarioRepository usuarioRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public LoginController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(
            @ModelAttribute LoginRequest loginRequest,
            Model model,
            HttpSession session) {

        Optional<Usuario> usuarioEncontrado =
                usuarioRepository.findByCorreo(loginRequest.getCorreo());

        if (usuarioEncontrado.isEmpty()) {

            model.addAttribute(
                    "error",
                    "Correo o contraseña incorrectos. Por favor intente nuevamente."
            );

            return "login";
        }

        Usuario usuario = usuarioEncontrado.get();

        if (!usuario.isActivo()) {
            model.addAttribute("error", "Tu cuenta está bloqueada. Contacta con el administrador.");
            return "login";
        }

        boolean contrasenaCorrecta =
                passwordEncoder.matches(
                        loginRequest.getContrasena(),
                        usuario.getContrasena()
                );

        if (!contrasenaCorrecta) {

            model.addAttribute(
                    "error",
                    "Correo o contraseña incorrectos. Por favor intente nuevamente."
            );

            return "login";
        }

        // Crear sesión del usuario
        session.setAttribute("usuarioId", usuario.getId());
        session.setAttribute("usuarioNombre", usuario.getNombre());
        session.setAttribute("usuarioCorreo", usuario.getCorreo());
        session.setAttribute("usuarioRol", usuario.getRol());

        return "redirect:/home";
    }
}
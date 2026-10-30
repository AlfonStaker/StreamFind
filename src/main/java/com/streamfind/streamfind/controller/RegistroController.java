package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.model.RegistroRequest;
import com.streamfind.streamfind.model.Usuario;
import com.streamfind.streamfind.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegistroController {

    private final UsuarioRepository usuarioRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public RegistroController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(
            @ModelAttribute RegistroRequest registroRequest,
            Model model) {

        if (registroRequest.getNombre() == null ||
            registroRequest.getNombre().trim().isEmpty()) {

            model.addAttribute("error", "El nombre es obligatorio.");
            return "registro";
        }

        if (registroRequest.getCorreo() == null ||
            registroRequest.getCorreo().trim().isEmpty()) {

            model.addAttribute("error", "El correo es obligatorio.");
            return "registro";
        }

        if (registroRequest.getContrasena() == null ||
            registroRequest.getContrasena().length() < 6) {

            model.addAttribute(
                    "error",
                    "La contraseña debe tener al menos 6 caracteres."
            );

            return "registro";
        }

        if (!registroRequest.getContrasena()
                .equals(registroRequest.getConfirmarContrasena())) {

            model.addAttribute(
                    "error",
                    "Las contraseñas no coinciden."
            );

            return "registro";
        }

        // Verificar si el correo ya está registrado
        if (usuarioRepository.existsByCorreo(
                registroRequest.getCorreo())) {

            model.addAttribute(
                    "error",
                    "El correo ya está registrado."
            );

            return "registro";
        }

        // Convertir la contraseña a un hash BCrypt
        String contrasenaEncriptada =
                passwordEncoder.encode(
                        registroRequest.getContrasena()
                );

        // Crear el usuario
        Usuario usuario = new Usuario();

        usuario.setNombre(registroRequest.getNombre());
        usuario.setCorreo(registroRequest.getCorreo());
        usuario.setContrasena(contrasenaEncriptada);
        usuario.setRol("USUARIO");
        usuario.setActivo(true);
        

        // Guardar usuario en MySQL
        usuarioRepository.save(usuario);

        return "redirect:/login";
    }
}
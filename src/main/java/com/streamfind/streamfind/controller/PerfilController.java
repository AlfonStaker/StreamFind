package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.model.Usuario;
import com.streamfind.streamfind.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;
import com.streamfind.streamfind.model.Suscripcion;
import com.streamfind.streamfind.repository.SuscripcionRepository;
import com.streamfind.streamfind.model.PlanSuscripcion;
import com.streamfind.streamfind.repository.PlanSuscripcionRepository;

@Controller
public class PerfilController {

    private final PlanSuscripcionRepository planSuscripcionRepository;

    private final UsuarioRepository usuarioRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    

        public PerfilController(
                UsuarioRepository usuarioRepository,
                SuscripcionRepository suscripcionRepository,
                PlanSuscripcionRepository planSuscripcionRepository) {

            this.usuarioRepository = usuarioRepository;
            this.suscripcionRepository = suscripcionRepository;
            this.planSuscripcionRepository = planSuscripcionRepository;
        }


    @GetMapping("/perfil")
    public String mostrarPerfil(HttpSession session, Model model) {

        Long usuarioId = obtenerUsuarioId(session);

        if (usuarioId == null) {
            return "redirect:/login";
        }

        Optional<Usuario> encontrado = usuarioRepository.findById(usuarioId);

        if (encontrado.isEmpty()) {
            session.invalidate();
            return "redirect:/login";
        }

        Usuario usuario = encontrado.get();

        model.addAttribute("perfilUsuario", usuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("rolUsuario", usuario.getRol());

        // Recuperar la suscripción más reciente del usuario.
        Optional<Suscripcion> suscripcion =
                suscripcionRepository
                        .findFirstByUsuarioIdAndEstadoOrderByFechaInicioDesc(
                                usuarioId, "Activa");

        model.addAttribute("suscripcionActual", suscripcion.orElse(null));

        return "perfil";
    }

        @GetMapping("/perfil/planes")
    public String mostrarPlanes(HttpSession session, Model model,
                                RedirectAttributes redirectAttributes) {

        Long usuarioId = obtenerUsuarioId(session);

        if (usuarioId == null) {
            return "redirect:/login";
        }

        Optional<Usuario> encontrado = usuarioRepository.findById(usuarioId);

        if (encontrado.isEmpty()) {
            session.invalidate();
            return "redirect:/login";
        }

        Usuario usuario = encontrado.get();

        // Los administradores no pueden cambiar su propio plan.
        if ("ADMIN".equalsIgnoreCase(usuario.getRol())) {
            return "redirect:/perfil";
        }

        Optional<Suscripcion> suscripcion =
                suscripcionRepository
                        .findFirstByUsuarioIdAndEstadoOrderByFechaInicioDesc(
                                usuarioId, "Activa");

        if (suscripcion.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "No se encontró una suscripción activa para tu cuenta.");
            return "redirect:/perfil";
        }

        PlanSuscripcion planBasico =
                planSuscripcionRepository.findByNombre("Básico").orElse(null);

        PlanSuscripcion planPremium =
                planSuscripcionRepository.findByNombre("Premium").orElse(null);

        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("correoUsuario", usuario.getCorreo());
        model.addAttribute("planActual", suscripcion.get().getPlan());
        model.addAttribute("planBasico", planBasico);
        model.addAttribute("planPremium", planPremium);

        return "perfil-planes";
    }

    @PostMapping("/perfil/guardar")
    public String guardarPerfil(
            @RequestParam String nombre,
            @RequestParam String correo,
            @RequestParam(required = false, defaultValue = "") String contrasenaActual,
            @RequestParam(required = false, defaultValue = "") String nuevaContrasena,
            @RequestParam(required = false, defaultValue = "") String confirmarContrasena,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long usuarioId = obtenerUsuarioId(session);
        if (usuarioId == null) {
            return "redirect:/login";
        }

        Optional<Usuario> encontrado = usuarioRepository.findById(usuarioId);
        if (encontrado.isEmpty()) {
            session.invalidate();
            return "redirect:/login";
        }

        Usuario usuario = encontrado.get();
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        String correoLimpio = correo == null ? "" : correo.trim().toLowerCase();

        if (nombreLimpio.isBlank() || correoLimpio.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "El nombre y el correo son obligatorios.");
            return "redirect:/perfil";
        }

        if (!correoLimpio.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            redirectAttributes.addFlashAttribute("error", "Ingresa un correo electrónico válido.");
            return "redirect:/perfil";
        }

        if (!correoLimpio.equalsIgnoreCase(usuario.getCorreo())
                && usuarioRepository.existsByCorreo(correoLimpio)) {
            redirectAttributes.addFlashAttribute("error", "Ese correo electrónico ya está registrado.");
            return "redirect:/perfil";
        }

        boolean quiereCambiarContrasena =
                !nuevaContrasena.isBlank() || !confirmarContrasena.isBlank()
                        || !contrasenaActual.isBlank();

        if (quiereCambiarContrasena) {
            if (contrasenaActual.isBlank()
                    || !passwordEncoder.matches(contrasenaActual, usuario.getContrasena())) {
                redirectAttributes.addFlashAttribute("error", "La contraseña actual es incorrecta.");
                return "redirect:/perfil";
            }

            if (nuevaContrasena.length() < 6) {
                redirectAttributes.addFlashAttribute("error", "La nueva contraseña debe tener al menos 6 caracteres.");
                return "redirect:/perfil";
            }

            if (!nuevaContrasena.equals(confirmarContrasena)) {
                redirectAttributes.addFlashAttribute("error", "La confirmación de la contraseña no coincide.");
                return "redirect:/perfil";
            }

            usuario.setContrasena(passwordEncoder.encode(nuevaContrasena));
        }

        usuario.setNombre(nombreLimpio);
        usuario.setCorreo(correoLimpio);
        usuarioRepository.save(usuario);

        // Refrescar los datos visibles en la sesión actual.
        session.setAttribute("usuarioNombre", usuario.getNombre());
        session.setAttribute("usuarioCorreo", usuario.getCorreo());
        session.setAttribute("usuarioRol", usuario.getRol());

        redirectAttributes.addFlashAttribute("exito", "Perfil actualizado correctamente.");
        return "redirect:/perfil";
    }

    private Long obtenerUsuarioId(HttpSession session) {
        Object id = session.getAttribute("usuarioId");
        if (id instanceof Long usuarioId) {
            return usuarioId;
        }
        if (id instanceof Number numero) {
            return numero.longValue();
        }
        return null;
    }
}

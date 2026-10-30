package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.model.Plataforma;
import com.streamfind.streamfind.service.PlataformaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/plataformas")
public class PlataformaAdminController {

    private final PlataformaService plataformaService;

    public PlataformaAdminController(PlataformaService plataformaService) {
        this.plataformaService = plataformaService;
    }

    @GetMapping
    public String mostrarPlataformas(
            HttpSession session,
            Model model) {

        if (!esAdministrador(session)) {
            return "redirect:/home";
        }

        model.addAttribute(
                "plataformas",
                plataformaService.obtenerTodas()
        );

        return "admin-plataformas";
    }

    @GetMapping("/editar/{id}")
    public String mostrarEditar(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (!esAdministrador(session)) {
            return "redirect:/home";
        }

        Plataforma plataforma =
                plataformaService.obtenerPorId(id);

        if (plataforma == null) {
            return "redirect:/admin/plataformas";
        }

        model.addAttribute("plataforma", plataforma);

        return "editar-plataforma";
    }

    @PostMapping("/editar")
    public String editarPlataforma(
            @ModelAttribute Plataforma plataforma,
            HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/home";
        }

        plataformaService.guardar(plataforma);

        return "redirect:/admin/plataformas?actualizada=true";
    }

    @PostMapping("/registrar")
    public String registrarPlataforma(
            @RequestParam String nombre,
            @RequestParam(required = false) String logo,
            @RequestParam(required = false) String url,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!esAdministrador(session)) {
            return "redirect:/home";
        }

        try {
            plataformaService.registrar(nombre, logo, url);
            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Plataforma registrada correctamente."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/plataformas";
    }

    @PostMapping("/desactivar/{id}")
    public String desactivarPlataforma(
            @PathVariable Long id,
            HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/home";
        }

        plataformaService.desactivar(id);

        return "redirect:/admin/plataformas?desactivada=true";
    }

    @PostMapping("/activar/{id}")
    public String activarPlataforma(
            @PathVariable Long id,
            HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/home";
        }

        plataformaService.activar(id);

        return "redirect:/admin/plataformas?activada=true";
    }

    

    private boolean esAdministrador(HttpSession session) {

        Object rol = session.getAttribute("usuarioRol");

        return rol != null &&
               rol.toString().equals("ADMIN");
    }
}
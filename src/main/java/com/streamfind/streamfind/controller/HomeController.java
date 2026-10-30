package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.repository.PlataformaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PlataformaRepository plataformaRepository;

    public HomeController(PlataformaRepository plataformaRepository) {
        this.plataformaRepository = plataformaRepository;
    }

    @GetMapping("/")
        public String inicio() {
            return "redirect:/login";
        }

    @GetMapping("/home")
    public String home(
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "nombreUsuario",
                session.getAttribute("usuarioNombre")
        );

        model.addAttribute(
                "plataformas",
                plataformaRepository.findByActivaTrue()
        );

        return "home";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login";
    }
}
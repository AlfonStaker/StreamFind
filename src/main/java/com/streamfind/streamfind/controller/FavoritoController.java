package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.model.Favorito;
import com.streamfind.streamfind.repository.FavoritoRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class FavoritoController {

    @Autowired
    private FavoritoRepository favoritoRepository;

    // Ver la lista de favoritos del usuario (Escenario 2)
    @GetMapping("/favoritos")
    public String verFavoritos(HttpSession session, Model model) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        if (usuarioId == null) {
            return "redirect:/login"; // Escenario 3: Si no hay sesión, redirige al login
        }

        List<Favorito> favoritos = favoritoRepository.findByUsuarioId(usuarioId);
        model.addAttribute("favoritos", favoritos);
        return "favoritos";
    }

    // Agregar a favoritos desde el detalle (Escenario 1)
    @PostMapping("/favoritos/agregar")
    public String agregarFavorito(@RequestParam int tmdbId,
                                  @RequestParam String titulo,
                                  @RequestParam String tipo,
                                  @RequestParam(required = false) String poster,
                                  HttpSession session) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        if (usuarioId == null) {
            return "redirect:/login";
        }

        // Validar si ya existe para no duplicar
        if (!favoritoRepository.existsByUsuarioIdAndTmdbId(usuarioId, tmdbId)) {
            Favorito fav = new Favorito(usuarioId, tmdbId, titulo, tipo, poster);
            favoritoRepository.save(fav);
        }

        return "redirect:/favoritos";
    }

    // Quitar de favoritos (Escenario 2)
    @PostMapping("/favoritos/eliminar")
    public String eliminarFavorito(@RequestParam int tmdbId, HttpSession session) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        if (usuarioId == null) {
            return "redirect:/login";
        }

        favoritoRepository.deleteByUsuarioIdAndTmdbId(usuarioId, tmdbId);
        return "redirect:/favoritos";
    }
}
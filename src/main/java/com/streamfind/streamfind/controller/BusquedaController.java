package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.repository.PlataformaRepository;
import com.streamfind.streamfind.service.TmdbService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Comparator;
import java.util.List;

@Controller
public class BusquedaController {

    private final TmdbService tmdbService;
    private final PlataformaRepository plataformaRepository;

    public BusquedaController(TmdbService tmdbService, PlataformaRepository plataformaRepository) {
        this.tmdbService = tmdbService;
        this.plataformaRepository = plataformaRepository;
    }

    @GetMapping("/buscar")
    public String buscar(
            @RequestParam String query,
            @RequestParam(required = false) Integer genero,
            @RequestParam(required = false) List<Long> plataformas,
            @RequestParam(required = false, defaultValue = "relevancia") String orden,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }

        var resultados = tmdbService.buscarPorTitulo(query);

        if (genero != null) {
            resultados = resultados.stream()
                    .filter(resultado -> resultado.getGenreIds() != null
                            && resultado.getGenreIds().contains(genero))
                    .toList();
        }

        if (plataformas != null && !plataformas.isEmpty()) {
            resultados = tmdbService.filtrarPorPlataformas(resultados, plataformas);
        }

        // HU-16: ordenamiento de resultados
        switch (orden) {
            case "anio" -> resultados = resultados.stream()
                    .sorted(Comparator.comparing(
                            r -> r.getAnio() == null || r.getAnio().isBlank() ? "0000" : r.getAnio(),
                            Comparator.reverseOrder()))
                    .toList();
            case "calificacion" -> resultados = resultados.stream()
                    .sorted(Comparator.comparing(r -> r.getVoteAverage() == null ? 0.0 : r.getVoteAverage(),
                            Comparator.reverseOrder()))
                    .toList();
            default -> { /* TMDB relevance order */ }
        }

        model.addAttribute("query", query);
        model.addAttribute("resultados", resultados);
        model.addAttribute("generos", tmdbService.obtenerGeneros());
        model.addAttribute("generoSeleccionado", genero);
        model.addAttribute("plataformasSeleccionadas", plataformas);
        model.addAttribute("plataformasDisponibles", plataformaRepository.findByActivaTrue());
        model.addAttribute("ordenSeleccionado", orden);

        return "resultados";
    }

    @GetMapping("/detalle")
    public String detalle(
            @RequestParam int id,
            @RequestParam String tipo,
            @RequestParam String titulo,
            @RequestParam(required = false) String anio,
            @RequestParam(required = false) String poster,
            HttpSession session,
            Model model) {

        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }

        var plataformas = tmdbService.obtenerPlataformasDisponibles(id, tipo);
        var detalle = tmdbService.obtenerDetalle(id, tipo);
        var reparto = tmdbService.obtenerReparto(id, tipo);
        var trailer = tmdbService.obtenerTrailer(id, tipo);

        model.addAttribute("id", id);
        model.addAttribute("titulo", titulo);
        model.addAttribute("tipo", tipo);
        model.addAttribute("anio", anio);
        model.addAttribute("poster", poster);
        model.addAttribute("plataformas", plataformas);
        model.addAttribute("detalleTmdb", detalle);
        model.addAttribute("reparto", reparto);
        model.addAttribute("trailer", trailer);

        return "detalle";
    }
}

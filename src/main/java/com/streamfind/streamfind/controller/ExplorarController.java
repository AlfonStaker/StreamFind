package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.repository.PlataformaRepository;
import com.streamfind.streamfind.service.TmdbService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
public class ExplorarController {
    private final TmdbService tmdbService;
    private final PlataformaRepository plataformaRepository;
    public ExplorarController(TmdbService tmdbService, PlataformaRepository plataformaRepository) {
        this.tmdbService = tmdbService; this.plataformaRepository = plataformaRepository;}
    

@GetMapping("/explorar")
public String explorar(
        @RequestParam(required = false) String query,
        @RequestParam(required = false) List<Integer> generos,
        @RequestParam(required = false) List<Long> plataformas,
        @RequestParam(required = false, defaultValue = "relevancia") String orden,
        HttpSession session,
        Model model) {

    if (session.getAttribute("usuarioId") == null) {
        return "redirect:/login";
    }

    var resultados = (query != null && !query.isBlank())
            ? tmdbService.buscarPorTitulo(query)
            : tmdbService.obtenerCatalogoPopular();

    // Filtrar por varios géneros: el título debe coincidir
    // con al menos uno de los géneros seleccionados.
    if (generos != null && !generos.isEmpty()) {
        resultados = resultados.stream()
                .filter(r -> r.getGenreIds() != null
                        && generos.stream().anyMatch(r.getGenreIds()::contains))
                .toList();
    }

    // Filtrar por plataformas.
    if (plataformas != null && !plataformas.isEmpty()) {
        resultados = tmdbService.filtrarPorPlataformas(resultados, plataformas);
    }

    // Ordenamiento.
    switch (orden) {
        case "anio" -> resultados = resultados.stream()
                .sorted(Comparator.comparing(
                        r -> r.getAnio() == null || r.getAnio().isBlank()
                                ? "0000" : r.getAnio(),
                        Comparator.reverseOrder()))
                .toList();

        case "calificacion" -> resultados = resultados.stream()
                .sorted(Comparator.comparing(
                        r -> r.getVoteAverage() == null
                                ? 0.0 : r.getVoteAverage(),
                        Comparator.reverseOrder()))
                .toList();

        default -> { }
    }

    model.addAttribute("query", query == null ? "" : query);
    model.addAttribute("resultados", resultados);
    model.addAttribute("generos", tmdbService.obtenerGeneros());
    model.addAttribute("generosSeleccionados",
            generos == null ? new ArrayList<Integer>() : generos);
    model.addAttribute("plataformasSeleccionadas", plataformas);
    model.addAttribute("plataformasDisponibles",
            plataformaRepository.findByActivaTrue());
    model.addAttribute("ordenSeleccionado", orden);
    model.addAttribute("nombreUsuario",
            session.getAttribute("usuarioNombre"));

    return "explorar";
}
}



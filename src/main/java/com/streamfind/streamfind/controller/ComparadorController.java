package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.model.Plan;
import com.streamfind.streamfind.model.Plataforma;
import com.streamfind.streamfind.repository.PlanRepository;
import com.streamfind.streamfind.repository.PlataformaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ComparadorController {

    private final PlataformaRepository plataformaRepository;
    private final PlanRepository planRepository;

    public ComparadorController(PlataformaRepository plataformaRepository,
                                PlanRepository planRepository) {
        this.plataformaRepository = plataformaRepository;
        this.planRepository = planRepository;
    }

    @GetMapping("/comparar")
    public String mostrarComparador(@RequestParam(required = false) List<Long> ids,
                                    HttpSession session,
                                    Model model) {
        List<Plataforma> plataformasActivas = plataformaRepository.findByActivaTrue();
        model.addAttribute("todasLasPlataformas", plataformasActivas);
        model.addAttribute("nombreUsuario", session.getAttribute("usuarioNombre"));

        List<Plataforma> plataformasSeleccionadas = new ArrayList<>();
        if (ids != null && !ids.isEmpty()) {
            plataformasSeleccionadas = plataformaRepository.findAllById(ids).stream()
                    .filter(Plataforma::isActiva)
                    .toList();
            model.addAttribute("plataformasSeleccionadas", plataformasSeleccionadas);

            if (ids.size() < 2 || ids.size() > 4 || plataformasSeleccionadas.size() != ids.stream().distinct().count()) {
                model.addAttribute("error", "Por favor, seleccione entre 2 y 4 plataformas activas diferentes para comparar.");
            } else if (plataformasSeleccionadas.size() < 2 || plataformasSeleccionadas.size() > 4) {
                model.addAttribute("error", "Por favor, seleccione entre 2 y 4 plataformas activas diferentes para comparar.");
            } else {
                Map<Long, List<Plan>> planesPorPlataforma = new LinkedHashMap<>();
                Map<Long, Map<String, Object>> resumenPorPlataforma = new HashMap<>();
                BigDecimal precioMinimoGlobal = null;

                for (Plataforma plataforma : plataformasSeleccionadas) {
                    List<Plan> planes = planRepository.findByPlataformaId(plataforma.getId());
                    planesPorPlataforma.put(plataforma.getId(), planes);

                    BigDecimal minimo = null;
                    BigDecimal maximo = null;
                    for (Plan plan : planes) {
                        BigDecimal precio = plan.getPrecio();
                        if (precio == null) continue;
                        if (minimo == null || precio.compareTo(minimo) < 0) minimo = precio;
                        if (maximo == null || precio.compareTo(maximo) > 0) maximo = precio;
                        if (precioMinimoGlobal == null || precio.compareTo(precioMinimoGlobal) < 0) {
                            precioMinimoGlobal = precio;
                        }
                    }

                    Map<String, Object> resumen = new HashMap<>();
                    resumen.put("minimo", minimo == null ? BigDecimal.ZERO : minimo);
                    resumen.put("maximo", maximo == null ? BigDecimal.ZERO : maximo);
                    resumen.put("cantidad", planes.size());
                    resumen.put("tienePlanes", !planes.isEmpty());
                    resumenPorPlataforma.put(plataforma.getId(), resumen);
                }

                model.addAttribute("planesPorPlataforma", planesPorPlataforma);
                model.addAttribute("resumenPorPlataforma", resumenPorPlataforma);
                model.addAttribute("precioMinimoGlobal", precioMinimoGlobal);
                model.addAttribute("comparacionValida", true);
            }
        }

        if (!model.containsAttribute("comparacionValida")) {
            model.addAttribute("comparacionValida", false);
        }
        return "comparar";
    }
}

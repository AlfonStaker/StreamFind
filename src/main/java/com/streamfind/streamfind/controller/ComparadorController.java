
package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.model.Plan;
import com.streamfind.streamfind.model.PlanSuscripcion;
import com.streamfind.streamfind.model.Plataforma;
import com.streamfind.streamfind.repository.PlanRepository;
import com.streamfind.streamfind.repository.PlanSuscripcionRepository;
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
    private final PlanSuscripcionRepository planSuscripcionRepository;

    public ComparadorController(
            PlataformaRepository plataformaRepository,
            PlanRepository planRepository,
            PlanSuscripcionRepository planSuscripcionRepository) {

        this.plataformaRepository = plataformaRepository;
        this.planRepository = planRepository;
        this.planSuscripcionRepository = planSuscripcionRepository;
    }

    @GetMapping("/comparar")
    public String mostrarComparador(
            @RequestParam(required = false) List<Long> ids,
            HttpSession session,
            Model model) {

        List<Plataforma> plataformasActivas =
                plataformaRepository.findByActivaTrue();

        model.addAttribute("todasLasPlataformas", plataformasActivas);
        model.addAttribute("nombreUsuario",
                session.getAttribute("usuarioNombre"));

        List<Plataforma> plataformasSeleccionadas = new ArrayList<>();

        if (ids != null && !ids.isEmpty()) {

            plataformasSeleccionadas = plataformaRepository.findAllById(ids)
                    .stream()
                    .filter(Plataforma::isActiva)
                    .toList();

            model.addAttribute("plataformasSeleccionadas",
                    plataformasSeleccionadas);

            if (ids.size() < 2 || ids.size() > 4
                    || plataformasSeleccionadas.size()
                    != ids.stream().distinct().count()) {

                model.addAttribute("error",
                        "Por favor, seleccione entre 2 y 4 plataformas activas diferentes para comparar.");

            } else {

                Map<Long, List<Plan>> planesPorPlataforma =
                        new LinkedHashMap<>();

                Map<Long, Map<String, Object>> resumenPorPlataforma =
                        new HashMap<>();

                BigDecimal precioMinimoGlobal = null;

                // Opciones que participarán en la comparación de precios.
                List<OpcionPrecio> opcionesPrecio = new ArrayList<>();

                // Obtener los planes de las plataformas seleccionadas.
                for (Plataforma plataforma : plataformasSeleccionadas) {

                    List<Plan> planes =
                            planRepository.findByPlataformaId(plataforma.getId());

                    planesPorPlataforma.put(plataforma.getId(), planes);

                    BigDecimal minimo = null;
                    BigDecimal maximo = null;

                    for (Plan plan : planes) {

                        BigDecimal precio = plan.getPrecio();

                        if (precio == null) {
                            continue;
                        }

                        if (minimo == null || precio.compareTo(minimo) < 0) {
                            minimo = precio;
                        }

                        if (maximo == null || precio.compareTo(maximo) > 0) {
                            maximo = precio;
                        }

                        if (precioMinimoGlobal == null
                                || precio.compareTo(precioMinimoGlobal) < 0) {

                            precioMinimoGlobal = precio;
                        }

                        // Registrar cada plan externo para la comparación.
                        opcionesPrecio.add(new OpcionPrecio(
                                plataforma.getNombre() + " - " + plan.getNombre(),
                                precio
                        ));
                    }

                    Map<String, Object> resumen = new HashMap<>();

                    resumen.put("minimo",
                            minimo == null ? BigDecimal.ZERO : minimo);

                    resumen.put("maximo",
                            maximo == null ? BigDecimal.ZERO : maximo);

                    resumen.put("cantidad", planes.size());
                    resumen.put("tienePlanes", !planes.isEmpty());

                    resumenPorPlataforma.put(plataforma.getId(), resumen);
                }

                // Recuperar los precios actuales de StreamFind.
                PlanSuscripcion planBasico =
                        planSuscripcionRepository.findByNombre("Básico")
                                .orElse(null);

                PlanSuscripcion planPremium =
                        planSuscripcionRepository.findByNombre("Premium")
                                .orElse(null);

                model.addAttribute("planBasico", planBasico);
                model.addAttribute("planPremium", planPremium);

                // Agregar Básico y Premium a la comparación.
                if (planBasico != null
                        && planBasico.getPrecioMensual() != null) {

                    opcionesPrecio.add(new OpcionPrecio(
                            "StreamFind Básico",
                            planBasico.getPrecioMensual()
                    ));
                }

                if (planPremium != null
                        && planPremium.getPrecioMensual() != null) {

                    opcionesPrecio.add(new OpcionPrecio(
                            "StreamFind Premium",
                            planPremium.getPrecioMensual()
                    ));
                }


                // Identificar el precio más económico y posibles empates.
                BigDecimal precioMinimoComparacion = null;
                List<String> opcionesMasEconomicas = new ArrayList<>();

                // Identificar el plan externo más económico.
                BigDecimal precioMinimoExterno = null;
                String nombrePlataformaGanadora = null;
                String nombrePlanGanador = null;

                for (Plataforma plataforma : plataformasSeleccionadas) {

                    List<Plan> planes = planesPorPlataforma.get(plataforma.getId());

                    for (Plan plan : planes) {

                        BigDecimal precio = plan.getPrecio();

                        if (precio == null) {
                            continue;
                        }

                        if (precioMinimoExterno == null
                                || precio.compareTo(precioMinimoExterno) < 0) {

                            precioMinimoExterno = precio;
                            nombrePlataformaGanadora = plataforma.getNombre();
                            nombrePlanGanador = plan.getNombre();
                        }
                    }
                }

                // Comparar todas las alternativas: plataformas y StreamFind.
                for (OpcionPrecio opcion : opcionesPrecio) {

                    if (precioMinimoComparacion == null
                            || opcion.precio().compareTo(precioMinimoComparacion) < 0) {

                        precioMinimoComparacion = opcion.precio();
                    }
                }

                if (precioMinimoComparacion != null) {

                    for (OpcionPrecio opcion : opcionesPrecio) {

                        if (opcion.precio().compareTo(precioMinimoComparacion) == 0) {
                            opcionesMasEconomicas.add(opcion.nombre());
                        }
                    }
                }

                // Enviar los datos del ganador externo a la vista.
                model.addAttribute("precioMinimoExterno", precioMinimoExterno);
                model.addAttribute("nombrePlataformaGanadora", nombrePlataformaGanadora);
                model.addAttribute("nombrePlanGanador", nombrePlanGanador);


                // Enviar los resultados a la vista.
                model.addAttribute("planesPorPlataforma",
                        planesPorPlataforma);

                model.addAttribute("resumenPorPlataforma",
                        resumenPorPlataforma);

                model.addAttribute("precioMinimoGlobal",
                        precioMinimoGlobal);

                model.addAttribute("precioMinimoComparacion",
                        precioMinimoComparacion);

                model.addAttribute("opcionesMasEconomicas",
                        opcionesMasEconomicas);

                model.addAttribute("comparacionPreciosDisponible",
                        precioMinimoComparacion != null);

                model.addAttribute("comparacionValida", true);
            }
        }

        if (!model.containsAttribute("comparacionValida")) {
            model.addAttribute("comparacionValida", false);
        }

        return "comparar";
    }

    // Representa cada alternativa que participa en la comparación.
    private record OpcionPrecio(String nombre, BigDecimal precio) {
    }
}

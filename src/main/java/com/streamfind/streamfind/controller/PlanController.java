package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.model.Plan;
import com.streamfind.streamfind.model.Plataforma;
import com.streamfind.streamfind.repository.PlanRepository;
import com.streamfind.streamfind.repository.PlataformaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Optional;

@Controller
@RequestMapping("/admin/planes")
public class PlanController {

    @Autowired
    private PlanRepository planRepository;

    @Autowired
    private PlataformaRepository plataformaRepository;

    @PostMapping("/guardar")
    public String registrarPlan(@RequestParam Long plataformaId,
                                @RequestParam String nombre,
                                @RequestParam String precioStr,
                                RedirectAttributes redirectAttributes) {

        Optional<Plataforma> plataformaOpt = plataformaRepository.findById(plataformaId);
        if (plataformaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Plataforma no encontrada.");
            return "redirect:/admin/plataformas"; 
        }

        Plataforma plataforma = plataformaOpt.get();

        // Validar que no se repita el plan en la misma plataforma
        if (planRepository.existsByNombreAndPlataforma(nombre, plataforma)) {
            redirectAttributes.addFlashAttribute("error", "El plan ya existe en esta plataforma");
            return "redirect:/admin/plataformas";
        }

        // Solución al problema de la retrospectiva: aceptar precios con coma o punto
        precioStr = precioStr.replace(",", ".");
        BigDecimal precio;
        try {
            precio = new BigDecimal(precioStr);
            if (precio.compareTo(BigDecimal.ZERO) < 0) {
                redirectAttributes.addFlashAttribute("error", "El precio debe ser un valor positivo");
                return "redirect:/admin/plataformas";
            }
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("error", "Debe ingresar un precio válido");
            return "redirect:/admin/plataformas";
        }

        // Guardar el plan exitosamente
        Plan nuevoPlan = new Plan(nombre, precio, plataforma);
        planRepository.save(nuevoPlan);

        redirectAttributes.addFlashAttribute("exito", "Plan registrado correctamente");
        return "redirect:/admin/plataformas";
    }
}
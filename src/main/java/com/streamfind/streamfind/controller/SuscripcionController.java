
package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.model.PlanSuscripcion;
import com.streamfind.streamfind.model.Suscripcion;
import com.streamfind.streamfind.model.Usuario;
import com.streamfind.streamfind.repository.PlanSuscripcionRepository;
import com.streamfind.streamfind.repository.SuscripcionRepository;
import com.streamfind.streamfind.repository.UsuarioRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Controller
public class SuscripcionController {

    private final UsuarioRepository usuarioRepository;
    private final PlanSuscripcionRepository planRepository;
    private final SuscripcionRepository suscripcionRepository;

    public SuscripcionController(
            UsuarioRepository usuarioRepository,
            PlanSuscripcionRepository planRepository,
            SuscripcionRepository suscripcionRepository) {

        this.usuarioRepository = usuarioRepository;
        this.planRepository = planRepository;
        this.suscripcionRepository = suscripcionRepository;
    }

    @PostMapping("/suscripcion/confirmar")
    @Transactional
    public String confirmarSuscripcion(
            @RequestParam Long planId,
            @RequestParam String correo,
            @RequestParam String numeroTarjeta,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // Verificar sesión
        Object idSesion = session.getAttribute("usuarioId");

        if (!(idSesion instanceof Number)) {
            return "redirect:/login";
        }

        Long usuarioId = ((Number) idSesion).longValue();

        Optional<Usuario> usuarioEncontrado =
                usuarioRepository.findById(usuarioId);

        if (usuarioEncontrado.isEmpty()) {
            session.invalidate();
            return "redirect:/login";
        }

        Usuario usuario = usuarioEncontrado.get();

        // Los administradores no pueden cambiar su propio plan
        if ("ADMIN".equalsIgnoreCase(usuario.getRol())) {
            redirectAttributes.addFlashAttribute(
                    "error", "Los administradores no pueden cambiar su propio plan.");

            return "redirect:/comparar";
        }

        // Validar correo
        if (correo == null
                || !correo.trim().equalsIgnoreCase(usuario.getCorreo())) {

            redirectAttributes.addFlashAttribute(
                    "error", "El correo ingresado no coincide con tu cuenta.");

            return "redirect:/comparar";
        }

        // Validar tarjeta referencial: exactamente 9 dígitos
        if (numeroTarjeta == null
                || !numeroTarjeta.matches("[0-9]{9}")) {

            redirectAttributes.addFlashAttribute(
                    "error", "El número de tarjeta debe contener exactamente 9 dígitos.");

            return "redirect:/comparar";
        }

        // Obtener plan seleccionado
        Optional<PlanSuscripcion> planEncontrado =
                planRepository.findById(planId);

        if (planEncontrado.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "El plan seleccionado no existe.");

            return "redirect:/comparar";
        }

        PlanSuscripcion plan = planEncontrado.get();

        // Solo permitir planes Básico y Premium activos
        if (!"Activo".equalsIgnoreCase(plan.getEstado())
                || (!"Básico".equalsIgnoreCase(plan.getNombre())
                && !"Premium".equalsIgnoreCase(plan.getNombre()))) {

            redirectAttributes.addFlashAttribute(
                    "error", "El plan seleccionado no está disponible.");

            return "redirect:/comparar";
        }

        BigDecimal precio = plan.getPrecioMensual();

        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            redirectAttributes.addFlashAttribute(
                    "error", "El precio del plan no es válido.");

            return "redirect:/comparar";
        }

        // Buscar suscripción activa
        Optional<Suscripcion> suscripcionAnterior =
                suscripcionRepository
                        .findFirstByUsuarioIdAndEstadoOrderByFechaInicioDesc(
                                usuarioId, "Activa");

        // Evitar contratar nuevamente el mismo plan
        if (suscripcionAnterior.isPresent()
                && suscripcionAnterior.get().getPlan().getId()
                .equals(plan.getId())) {

            redirectAttributes.addFlashAttribute(
                    "error", "Ya tienes este plan contratado.");

            return "redirect:/comparar";
        }

        LocalDate hoy = LocalDate.now();

        // Finalizar suscripción anterior y conservar historial
        if (suscripcionAnterior.isPresent()) {

            Suscripcion anterior = suscripcionAnterior.get();

            anterior.setEstado("Finalizada");
            anterior.setFechaFin(hoy);

            suscripcionRepository.save(anterior);
        }

        // Registrar nueva suscripción
        Suscripcion nueva = new Suscripcion();

        nueva.setUsuario(usuario);
        nueva.setPlan(plan);
        nueva.setPrecioPagado(precio);
        nueva.setFechaInicio(hoy);
        nueva.setFechaFin(hoy.plusMonths(1));
        nueva.setEstado("Activa");
        nueva.setEsCortesia(false);

        suscripcionRepository.save(nueva);

        redirectAttributes.addFlashAttribute(
                "exito",
                "¡Suscripción activada! Ahora tienes el plan "
                        + plan.getNombre() + ".");

        return "redirect:/perfil";
    }
}


package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.model.Usuario;
import com.streamfind.streamfind.model.Suscripcion;
import com.streamfind.streamfind.model.PlanSuscripcion;

import com.streamfind.streamfind.repository.UsuarioRepository;
import com.streamfind.streamfind.repository.SuscripcionRepository;
import com.streamfind.streamfind.repository.PlanSuscripcionRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioAdminController {

    private static final int TAMANO_PAGINA = 6;

    private final UsuarioRepository usuarioRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final PlanSuscripcionRepository planSuscripcionRepository;

    public UsuarioAdminController(
            UsuarioRepository usuarioRepository,
            SuscripcionRepository suscripcionRepository,
            PlanSuscripcionRepository planSuscripcionRepository) {

        this.usuarioRepository = usuarioRepository;
        this.suscripcionRepository = suscripcionRepository;
        this.planSuscripcionRepository = planSuscripcionRepository;
    }

    @GetMapping
    public String mostrarUsuarios(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "0") int page,
            HttpSession session,
            Model model) {

        if (!esAdministrador(session)) return "redirect:/home";

        int paginaSegura = Math.max(page, 0);

        Pageable pageable = PageRequest.of(
                paginaSegura,
                TAMANO_PAGINA,
                Sort.by("id").ascending());

        Page<Usuario> paginaUsuarios;

        if (q == null || q.isBlank()) {
            paginaUsuarios = usuarioRepository.findAll(pageable);
        } else {
            String busqueda = q.trim();

            paginaUsuarios = usuarioRepository
                    .findByNombreContainingIgnoreCaseOrCorreoContainingIgnoreCase(
                            busqueda, busqueda, pageable);
        }

        long activos = usuarioRepository.findAll()
                .stream()
                .filter(Usuario::isActivo)
                .count();

        // Recuperar la suscripción activa de cada usuario de la página.
        Map<Long, Suscripcion> suscripcionesActuales = new HashMap<>();

        for (Usuario usuario : paginaUsuarios.getContent()) {

            suscripcionRepository
                    .findFirstByUsuarioIdAndEstadoOrderByFechaInicioDesc(
                            usuario.getId(), "Activa")
                    .ifPresent(suscripcion ->
                            suscripcionesActuales.put(usuario.getId(), suscripcion));
        }

        // Obtener los planes disponibles desde la base de datos.
        List<PlanSuscripcion> planesDisponibles = new ArrayList<>();

        for (String nombre : List.of("Gratis", "Básico", "Premium")) {

            planSuscripcionRepository.findByNombre(nombre)
                    .filter(plan -> "Activo".equalsIgnoreCase(plan.getEstado()))
                    .ifPresent(planesDisponibles::add);
        }

        model.addAttribute("paginaUsuarios", paginaUsuarios);
        model.addAttribute("usuarios", paginaUsuarios.getContent());
        model.addAttribute("busqueda", q == null ? "" : q.trim());
        model.addAttribute("paginaActual", paginaUsuarios.getNumber());
        model.addAttribute("totalPaginas", paginaUsuarios.getTotalPages());
        model.addAttribute("totalUsuarios", paginaUsuarios.getTotalElements());
        model.addAttribute("totalActivos", activos);
        model.addAttribute("nombreUsuario", session.getAttribute("usuarioNombre"));

        model.addAttribute("suscripcionesActuales", suscripcionesActuales);
        model.addAttribute("planesDisponibles", planesDisponibles);

        return "admin-usuarios";
    }

    @PostMapping("/{id}/rol")
    public String cambiarRol(
            @PathVariable Long id,
            @RequestParam String rol,
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "0") int page,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!esAdministrador(session)) return "redirect:/home";

        Object idSesion = session.getAttribute("usuarioId");

        if (idSesion instanceof Number numero && numero.longValue() == id) {
            redirectAttributes.addFlashAttribute(
                    "error", "No puedes cambiar tu propio rol.");
            return volverALista(q, page);
        }

        if (!"ADMIN".equals(rol) && !"USUARIO".equals(rol)) {
            redirectAttributes.addFlashAttribute(
                    "error", "El rol seleccionado no es válido.");
            return volverALista(q, page);
        }

        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "No se encontró el usuario seleccionado.");
        } else {
            usuario.setRol(rol);
            usuarioRepository.save(usuario);

            redirectAttributes.addFlashAttribute(
                    "exito", "Rol actualizado correctamente.");
        }

        return volverALista(q, page);
    }

    @PostMapping("/{id}/nivel")
    @Transactional
    public String cambiarNivel(
            @PathVariable Long id,
            @RequestParam Long planId,
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "0") int page,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!esAdministrador(session)) return "redirect:/home";

        // Impedir que el administrador modifique su propia suscripción.
        Object idSesion = session.getAttribute("usuarioId");

        if (idSesion instanceof Number numero && numero.longValue() == id) {
            redirectAttributes.addFlashAttribute(
                    "error", "No puedes modificar tu propio nivel de servicio.");
            return volverALista(q, page);
        }

        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "No se encontró el usuario seleccionado.");
            return volverALista(q, page);
        }

        PlanSuscripcion planNuevo = planSuscripcionRepository
                .findById(planId)
                .orElse(null);

        if (planNuevo == null
                || !"Activo".equalsIgnoreCase(planNuevo.getEstado())
                || (!"Gratis".equalsIgnoreCase(planNuevo.getNombre())
                && !"Básico".equalsIgnoreCase(planNuevo.getNombre())
                && !"Premium".equalsIgnoreCase(planNuevo.getNombre()))) {

            redirectAttributes.addFlashAttribute(
                    "error", "El nivel seleccionado no es válido o no está disponible.");
            return volverALista(q, page);
        }

        Optional<Suscripcion> suscripcionAnterior =
                suscripcionRepository
                        .findFirstByUsuarioIdAndEstadoOrderByFechaInicioDesc(
                                id, "Activa");

        // Evitar registrar nuevamente el mismo nivel.
        if (suscripcionAnterior.isPresent()
                && suscripcionAnterior.get().getPlan().getId()
                        .equals(planNuevo.getId())) {

            redirectAttributes.addFlashAttribute(
                    "error", "El usuario ya tiene ese nivel de servicio.");
            return volverALista(q, page);
        }

        LocalDate hoy = LocalDate.now();

        // Finalizar la suscripción anterior sin eliminar su historial.
        if (suscripcionAnterior.isPresent()) {

            Suscripcion anterior = suscripcionAnterior.get();

            anterior.setEstado("Finalizada");
            anterior.setFechaFin(hoy);

            suscripcionRepository.save(anterior);
        }

        // Crear el nuevo registro.
        Suscripcion nueva = new Suscripcion();

        nueva.setUsuario(usuario);
        nueva.setPlan(planNuevo);

        BigDecimal precio = planNuevo.getPrecioMensual();

        nueva.setPrecioPagado(precio);
        nueva.setFechaInicio(hoy);

        if ("Gratis".equalsIgnoreCase(planNuevo.getNombre())) {
            nueva.setFechaFin(null);
        } else {
            nueva.setFechaFin(hoy.plusMonths(1));
        }

        nueva.setEstado("Activa");
        nueva.setEsCortesia(false);

        suscripcionRepository.save(nueva);

        redirectAttributes.addFlashAttribute(
                "exito",
                "Nivel de servicio de " + usuario.getNombre()
                        + " actualizado a " + planNuevo.getNombre() + ".");

        return volverALista(q, page);
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activo,
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "0") int page,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!esAdministrador(session)) return "redirect:/home";

        Object idSesion = session.getAttribute("usuarioId");

        if (idSesion instanceof Number numero
                && numero.longValue() == id && !activo) {

            redirectAttributes.addFlashAttribute(
                    "error", "No puedes bloquear tu propia cuenta.");
            return volverALista(q, page);
        }

        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "No se encontró el usuario seleccionado.");
        } else {
            usuario.setActivo(activo);
            usuarioRepository.save(usuario);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    activo ? "Usuario activado correctamente."
                            : "Usuario bloqueado correctamente.");
        }

        return volverALista(q, page);
    }

    @GetMapping("/reportes")
    public String mostrarReportes(HttpSession session) {
        if (!esAdministrador(session)) return "redirect:/home";
        return "redirect:/admin/usuarios?reportesPendientes=true";
    }

    private String volverALista(String q, int page) {

        String consulta = (q == null || q.isBlank())
                ? ""
                : "&q=" + java.net.URLEncoder.encode(
                        q, java.nio.charset.StandardCharsets.UTF_8);

        return "redirect:/admin/usuarios?page="
                + Math.max(page, 0) + consulta;
    }

    private boolean esAdministrador(HttpSession session) {
        Object rol = session.getAttribute("usuarioRol");
        return rol != null && "ADMIN".equals(rol.toString());
    }
}

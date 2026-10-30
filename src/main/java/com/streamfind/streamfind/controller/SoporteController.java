package com.streamfind.streamfind.controller;

import com.streamfind.streamfind.model.ReporteSoporte;
import com.streamfind.streamfind.model.Usuario;
import com.streamfind.streamfind.repository.ReporteSoporteRepository;
import com.streamfind.streamfind.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Optional;

@Controller
public class SoporteController {
    private final ReporteSoporteRepository reportes;
    private final UsuarioRepository usuarios;

    public SoporteController(ReporteSoporteRepository reportes, UsuarioRepository usuarios) {
        this.reportes = reportes;
        this.usuarios = usuarios;
    }

    @GetMapping("/ayuda")
    public String ayuda(HttpSession session, Model model) {
        Long id = usuarioId(session);
        if (id == null) return "redirect:/login";
        model.addAttribute("misReportes", reportes.findByUsuarioIdOrderByFechaRegistroDesc(id));
        return "centro-ayuda";
    }

    @PostMapping("/ayuda/ticket")
    public String crearTicket(@RequestParam String tema, @RequestParam String descripcion,
                              @RequestParam(required = false) MultipartFile captura,
                              HttpSession session, RedirectAttributes ra) {
        Long id = usuarioId(session);
        if (id == null) return "redirect:/login";
        String asunto = tema == null ? "" : tema.trim();
        String detalle = descripcion == null ? "" : descripcion.trim();
        if (asunto.isBlank() || detalle.isBlank()) {
            ra.addFlashAttribute("error", "Completa el tema y la descripción del problema.");
            return "redirect:/ayuda#ticket";
        }
        if (asunto.length() > 140 || detalle.length() > 5000) {
            ra.addFlashAttribute("error", "El tema admite hasta 140 caracteres y la descripción hasta 5000.");
            return "redirect:/ayuda#ticket";
        }
        try {
            ReporteSoporte r = new ReporteSoporte();
            Optional<Usuario> u = usuarios.findById(id);
            if (u.isEmpty()) return "redirect:/login";
            r.setUsuario(u.get()); r.setTema(asunto); r.setDescripcion(detalle);
            if (captura != null && !captura.isEmpty()) {
                String tipo = captura.getContentType();
                if (tipo == null || !tipo.startsWith("image/")) {
                    ra.addFlashAttribute("error", "El archivo adjunto debe ser una imagen.");
                    return "redirect:/ayuda#ticket";
                }
                if (captura.getSize() > 5 * 1024 * 1024) {
                    ra.addFlashAttribute("error", "La imagen no debe superar los 5 MB.");
                    return "redirect:/ayuda#ticket";
                }
                r.setArchivoNombre(StringUtils.cleanPath(captura.getOriginalFilename() == null ? "captura" : captura.getOriginalFilename()));
                r.setArchivoTipo(tipo); r.setArchivoDatos(captura.getBytes());
            }
            r.setEstado("En Revisión");
            reportes.save(r);
            ra.addFlashAttribute("exito", "Tu ticket se envió correctamente. Puedes revisar su estado en esta página.");
        } catch (IOException e) {
            ra.addFlashAttribute("error", "No se pudo leer la imagen adjunta.");
        }
        return "redirect:/ayuda";
    }

    @GetMapping("/admin/reportes")
    public String listaReportes(HttpSession session, Model model) {
        if (!esAdmin(session)) return "redirect:/home";
        model.addAttribute("reportes", reportes.findAllByOrderByFechaRegistroDesc());
        return "admin-reportes";
    }

    @GetMapping("/admin/reportes/{id}")
    public String detalleReporte(@PathVariable Long id, HttpSession session, Model model) {
        if (!esAdmin(session)) return "redirect:/home";
        Optional<ReporteSoporte> r = reportes.findById(id);
        if (r.isEmpty()) return "redirect:/admin/reportes";
        model.addAttribute("reporte", r.get());
        return "detalle-reporte";
    }

    @PostMapping("/admin/reportes/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam String estado,
                                HttpSession session, RedirectAttributes ra) {
        if (!esAdmin(session)) return "redirect:/home";
        if (!estado.equals("En Revisión") && !estado.equals("Resuelto")) return "redirect:/admin/reportes";
        reportes.findById(id).ifPresent(r -> { r.setEstado(estado); reportes.save(r); });
        ra.addFlashAttribute("exito", "Estado del reporte actualizado.");
        return "redirect:/admin/reportes/" + id;
    }

    @GetMapping("/admin/reportes/{id}/captura")
    public ResponseEntity<ByteArrayResource> descargarCaptura(@PathVariable Long id, HttpSession session) {
        if (!esAdmin(session)) return ResponseEntity.status(403).build();
        Optional<ReporteSoporte> encontrado = reportes.findById(id);
        if (encontrado.isEmpty() || encontrado.get().getArchivoDatos() == null) return ResponseEntity.notFound().build();
        ReporteSoporte r = encontrado.get();
        MediaType tipo;
        try { tipo = MediaType.parseMediaType(r.getArchivoTipo()); } catch (Exception e) { tipo = MediaType.APPLICATION_OCTET_STREAM; }
        return ResponseEntity.ok().contentType(tipo)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + r.getArchivoNombre().replace("\"", "") + "\"")
                .body(new ByteArrayResource(r.getArchivoDatos()));
    }

    private Long usuarioId(HttpSession s) {
        Object v = s.getAttribute("usuarioId");
        if (v instanceof Number n) return n.longValue();
        return null;
    }
    private boolean esAdmin(HttpSession s) { return "ADMIN".equals(String.valueOf(s.getAttribute("usuarioRol"))); }
}

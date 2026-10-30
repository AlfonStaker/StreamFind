package com.streamfind.streamfind.config;

import com.streamfind.streamfind.model.Usuario;
import com.streamfind.streamfind.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class UsuarioActivoInterceptor implements HandlerInterceptor {

    private final UsuarioRepository usuarioRepository;

    public UsuarioActivoInterceptor(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioId") == null) {
            return true;
        }

        Object idSesion = session.getAttribute("usuarioId");
        if (!(idSesion instanceof Number numero)) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login?bloqueada=true");
            return false;
        }

        Usuario usuario = usuarioRepository.findById(numero.longValue()).orElse(null);
        if (usuario == null || !usuario.isActivo()) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login?bloqueada=true");
            return false;
        }

        return true;
    }
}

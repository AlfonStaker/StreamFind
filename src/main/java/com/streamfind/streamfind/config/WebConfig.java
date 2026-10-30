package com.streamfind.streamfind.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final UsuarioActivoInterceptor usuarioActivoInterceptor;

    public WebConfig(UsuarioActivoInterceptor usuarioActivoInterceptor) {
        this.usuarioActivoInterceptor = usuarioActivoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(usuarioActivoInterceptor)
                .excludePathPatterns(
                        "/login", "/registro", "/error", "/favicon.ico",
                        "/*.css", "/*.js", "/img/**", "/images/**", "/webjars/**"
                );
    }
}

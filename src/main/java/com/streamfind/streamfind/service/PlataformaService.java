package com.streamfind.streamfind.service;

import com.streamfind.streamfind.model.Plataforma;
import com.streamfind.streamfind.repository.PlataformaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlataformaService {

    private final PlataformaRepository plataformaRepository;

    public PlataformaService(PlataformaRepository plataformaRepository) {
        this.plataformaRepository = plataformaRepository;
    }

    public List<Plataforma> obtenerTodas() {
        return plataformaRepository.findAll();
    }

    public Plataforma obtenerPorId(Long id) {
        return plataformaRepository.findById(id)
                .orElse(null);
    }

    public Plataforma guardar(Plataforma plataforma) {
        return plataformaRepository.save(plataforma);
    }

    public Plataforma registrar(String nombre, String logo, String url) {
        String nombreNormalizado = nombre == null ? "" : nombre.trim();
        String logoNormalizado = logo == null ? "" : logo.trim();
        String urlNormalizada = url == null ? "" : url.trim();

        if (nombreNormalizado.isBlank()) {
            throw new IllegalArgumentException("El nombre de la plataforma es obligatorio.");
        }

        if (plataformaRepository.findByNombreIgnoreCase(nombreNormalizado).isPresent()) {
            throw new IllegalArgumentException("La plataforma ya existe.");
        }

        Plataforma plataforma = new Plataforma(
                nombreNormalizado,
                logoNormalizado,
                urlNormalizada,
                true
        );

        return plataformaRepository.save(plataforma);
    }

    public void desactivar(Long id) {

        Plataforma plataforma =
                plataformaRepository.findById(id)
                        .orElse(null);

        if (plataforma != null) {
            plataforma.setActiva(false);
            plataformaRepository.save(plataforma);
        }
    }

    public void activar(Long id) {
        Plataforma plataforma = plataformaRepository.findById(id).orElse(null);

        if (plataforma != null) {
            plataforma.setActiva(true);
            plataformaRepository.save(plataforma);
        }
    }
}
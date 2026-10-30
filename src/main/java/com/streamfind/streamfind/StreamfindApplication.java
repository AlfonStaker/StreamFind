package com.streamfind.streamfind;

import com.streamfind.streamfind.model.Plan;
import com.streamfind.streamfind.model.Plataforma;
import com.streamfind.streamfind.repository.PlanRepository;
import com.streamfind.streamfind.repository.PlataformaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@SpringBootApplication
public class StreamfindApplication {

    public static void main(String[] args) {
        SpringApplication.run(StreamfindApplication.class, args);
    }

    @Bean
    CommandLineRunner cargarDatosIniciales(
            PlataformaRepository plataformaRepository,
            PlanRepository planRepository) {

        return args -> {
            // Crear plataformas base solamente si todavía no existen.
            asegurarPlataforma(plataformaRepository, "Netflix",
                    "https://cdn.simpleicons.org/netflix", "https://www.netflix.com");
            asegurarPlataforma(plataformaRepository, "Prime Video",
                    "https://cdn.simpleicons.org/primevideo", "https://www.primevideo.com");
            asegurarPlataforma(plataformaRepository, "Disney+",
                    "https://cdn.simpleicons.org/disneyplus", "https://www.disneyplus.com");
            asegurarPlataforma(plataformaRepository, "Max",
                    "https://cdn.simpleicons.org/hbo", "https://www.max.com");
            asegurarPlataforma(plataformaRepository, "Apple TV+",
                    "https://cdn.simpleicons.org/appletv", "https://tv.apple.com");

            // Precios de demostración basados en el prototipo de StreamFind.
            // Solo se insertan si la plataforma no tiene planes, para evitar duplicados.
            registrarPlanesSiVacio(plataformaRepository, planRepository, "Netflix", List.of(
                    new PlanInicial("Básico con anuncios", "18.90"),
                    new PlanInicial("Estándar", "38.90"),
                    new PlanInicial("Premium", "49.90")
            ));
            registrarPlanesSiVacio(plataformaRepository, planRepository, "Disney+", List.of(
                    new PlanInicial("Básico", "24.90"),
                    new PlanInicial("Premium", "39.90")
            ));
            registrarPlanesSiVacio(plataformaRepository, planRepository, "Max", List.of(
                    new PlanInicial("Con anuncios", "18.90"),
                    new PlanInicial("Básico", "24.90"),
                    new PlanInicial("Ultimate", "44.90")
            ));
            registrarPlanesSiVacio(plataformaRepository, planRepository, "Prime Video", List.of(
                    new PlanInicial("Prime Video", "12.90")
            ));
            registrarPlanesSiVacio(plataformaRepository, planRepository, "Apple TV+", List.of(
                    new PlanInicial("Apple TV+", "29.90")
            ));
        };
    }

    private void asegurarPlataforma(PlataformaRepository repository,
                                    String nombre, String logo, String url) {
        if (repository.findByNombreIgnoreCase(nombre).isEmpty()) {
            repository.save(new Plataforma(nombre, logo, url, true));
        }
    }

    private void registrarPlanesSiVacio(PlataformaRepository plataformaRepository,
                                        PlanRepository planRepository,
                                        String nombrePlataforma,
                                        List<PlanInicial> planesIniciales) {
        Optional<Plataforma> plataformaOpt = plataformaRepository.findByNombreIgnoreCase(nombrePlataforma);
        if (plataformaOpt.isEmpty()) {
            return;
        }

        Plataforma plataforma = plataformaOpt.get();
        if (!planRepository.findByPlataformaId(plataforma.getId()).isEmpty()) {
            return;
        }

        for (PlanInicial inicial : planesIniciales) {
            planRepository.save(new Plan(
                    inicial.nombre(), new BigDecimal(inicial.precio()), plataforma));
        }
    }

    private record PlanInicial(String nombre, String precio) {}
}

package com.streamfind.streamfind.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import com.streamfind.streamfind.model.TmdbGenero;
import com.streamfind.streamfind.model.TmdbResultado;
import com.streamfind.streamfind.model.TmdbDetalle;
import com.streamfind.streamfind.model.TmdbReparto;

import com.streamfind.streamfind.model.TmdbProveedor;
import com.streamfind.streamfind.model.Plataforma;
import com.streamfind.streamfind.repository.PlataformaRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.time.LocalDate;

@Service
public class TmdbService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final PlataformaRepository plataformaRepository;

    @Value("${tmdb.api.token}")
    private String token;

    @Value("${tmdb.api.url}")
    private String baseUrl;

    public TmdbService(
                ObjectMapper objectMapper,
                PlataformaRepository plataformaRepository) {

                this.restClient = RestClient.builder().build();
                this.objectMapper = objectMapper;
                this.plataformaRepository = plataformaRepository;
                }


    /**
     * Obtiene películas y series estrenadas durante los últimos seis meses,
     * ordenadas por popularidad para la sección Explorar.
     *
     * TMDB no ofrece una ventana de tendencias de seis meses en /trending;
     * por eso se usa /discover/movie y /discover/tv con rangos de fechas.
     */
    public List<TmdbResultado> obtenerCatalogoPopular() {
        try {
            LocalDate hoy = LocalDate.now();
            LocalDate desde = hoy.minusMonths(6);

            List<TmdbResultado> lista = new ArrayList<>();

            // TMDB devuelve cada endpoint ordenado por popularidad descendente.
            agregarResultadosDescubrimiento(
                    "/discover/movie?language=es-ES&region=PE"
                            + "&sort_by=popularity.desc"
                            + "&primary_release_date.gte=" + desde
                            + "&primary_release_date.lte=" + hoy
                            + "&page=1",
                    "Película",
                    lista
            );

            agregarResultadosDescubrimiento(
                    "/discover/tv?language=es-ES"
                            + "&sort_by=popularity.desc"
                            + "&first_air_date.gte=" + desde
                            + "&first_air_date.lte=" + hoy
                            + "&page=1",
                    "Serie",
                    lista
            );

            // Unificar películas y series en un orden común por popularidad.
            lista.sort(Comparator.comparing(
                    TmdbResultado::getPopularidad,
                    Comparator.nullsLast(Comparator.reverseOrder())
            ));

            return lista;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void agregarResultadosDescubrimiento(
            String endpoint,
            String tipo,
            List<TmdbResultado> lista) {

        String respuesta = restClient.get()
                .uri(baseUrl + endpoint)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .retrieve()
                .body(String.class);

        JsonNode resultados = objectMapper.readTree(respuesta).path("results");
        if (!resultados.isArray()) {
            return;
        }

        for (JsonNode r : resultados) {
            String titulo = tipo.equals("Película")
                    ? r.path("title").asString("")
                    : r.path("name").asString("");

            String fecha = tipo.equals("Película")
                    ? r.path("release_date").asString("")
                    : r.path("first_air_date").asString("");

            String anio = fecha.length() >= 4 ? fecha.substring(0, 4) : "";
            String posterPath = r.path("poster_path").asString("");
            String poster = posterPath.isBlank()
                    ? null
                    : "https://image.tmdb.org/t/p/w500" + posterPath;

            List<Integer> idsGenero = new ArrayList<>();
            for (JsonNode g : r.path("genre_ids")) {
                idsGenero.add(g.asInt());
            }

            lista.add(new TmdbResultado(
                    titulo,
                    tipo,
                    anio,
                    poster,
                    r.path("id").asInt(),
                    idsGenero,
                    r.path("vote_average").asDouble(0.0),
                    r.path("popularity").asDouble(0.0)
            ));
        }
    }

    public List<TmdbResultado> buscarPorTitulo(String titulo) {

    try {

        List<TmdbResultado> lista = new ArrayList<>();

        //1. BUSCAR PELÍCULAS Y SERIES POR TÍTULO

        String respuesta = restClient.get()
                .uri(
                        baseUrl + "/search/multi?query={query}&language=es-ES",
                        titulo
                )
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .header(
                        HttpHeaders.ACCEPT,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .retrieve()
                .body(String.class);

        JsonNode resultados =
                objectMapper.readTree(respuesta).get("results");

        if (resultados != null) {

            for (JsonNode resultado : resultados) {

                String mediaType =
                        resultado.path("media_type").asString();

                // Solo queremos películas y series
                if (!mediaType.equals("movie") &&
                    !mediaType.equals("tv")) {

                    continue;
                }

                String tituloResultado;

                if (mediaType.equals("movie")) {
                    tituloResultado =
                            resultado.path("title").asString();
                } else {
                    tituloResultado =
                            resultado.path("name").asString();
                }

                String fecha;

                if (mediaType.equals("movie")) {
                    fecha =
                            resultado.path("release_date").asString();
                } else {
                    fecha =
                            resultado.path("first_air_date").asString();
                }

                String anio = "";

                if (fecha != null && fecha.length() >= 4) {
                    anio = fecha.substring(0, 4);
                }

                String posterPath =
                        resultado.path("poster_path").asString("");

                String posterUrl = null;

                if (!posterPath.isEmpty()) {
                    posterUrl =
                            "https://image.tmdb.org/t/p/w500"
                            + posterPath;
                }

                String tipo =
                        mediaType.equals("movie")
                        ? "Película"
                        : "Serie";

                List<Integer> genreIds = new ArrayList<>();

                for (JsonNode genero : resultado.path("genre_ids")) {
                    genreIds.add(genero.asInt());
                }

                lista.add(
                        new TmdbResultado(
                                tituloResultado,
                                tipo,
                                anio,
                                posterUrl,
                                resultado.path("id").asInt(),
                                genreIds,
                                resultado.path("vote_average").asDouble(0.0)
                        )
                );
            }
        }


        // 2. BUSCAR SI EL TEXTO CORRESPONDE A UN ACTOR

        String respuestaActor = restClient.get()
                .uri(
                        baseUrl + "/search/person?query={query}&language=es-ES",
                        titulo
                )
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .header(
                        HttpHeaders.ACCEPT,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .retrieve()
                .body(String.class);

        JsonNode resultadosActor =
                objectMapper.readTree(respuestaActor).get("results");


        if (resultadosActor != null &&
            !resultadosActor.isEmpty()) {

            // Tomamos el primer actor encontrado
            int actorId =
                    resultadosActor.get(0).path("id").asInt();


            // 3. OBTENER LAS PELÍCULAS Y SERIES DEL ACTOR

            String respuestaCreditos = restClient.get()
                    .uri(
                            baseUrl +
                            "/person/{id}/combined_credits?language=es-ES",
                            actorId
                    )
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + token
                    )
                    .header(
                            HttpHeaders.ACCEPT,
                            MediaType.APPLICATION_JSON_VALUE
                    )
                    .retrieve()
                    .body(String.class);

            JsonNode cast =
                    objectMapper.readTree(respuestaCreditos).get("cast");


            if (cast != null) {

                for (JsonNode resultado : cast) {

                    String mediaType =
                            resultado.path("media_type").asString();

                    if (!mediaType.equals("movie") &&
                        !mediaType.equals("tv")) {

                        continue;
                    }

                    String tituloResultado;

                    if (mediaType.equals("movie")) {
                        tituloResultado =
                                resultado.path("title").asString();
                    } else {
                        tituloResultado =
                                resultado.path("name").asString();
                    }

                    String fecha;

                    if (mediaType.equals("movie")) {
                        fecha =
                                resultado.path("release_date").asString();
                    } else {
                        fecha =
                                resultado.path("first_air_date").asString();
                    }

                    String anio = "";

                    if (fecha != null && fecha.length() >= 4) {
                        anio = fecha.substring(0, 4);
                    }

                    String posterPath =
                            resultado.path("poster_path").asString("");

                    String posterUrl = null;

                    if (!posterPath.isEmpty()) {
                        posterUrl =
                                "https://image.tmdb.org/t/p/w500"
                                + posterPath;
                    }

                    String tipo =
                            mediaType.equals("movie")
                            ? "Película"
                            : "Serie";

                    List<Integer> genreIds = new ArrayList<>();

                    for (JsonNode genero :
                            resultado.path("genre_ids")) {

                        genreIds.add(genero.asInt());
                    }

                    lista.add(
                            new TmdbResultado(
                                    tituloResultado,
                                    tipo,
                                    anio,
                                    posterUrl,
                                    resultado.path("id").asInt(),
                                    genreIds,
                                    resultado.path("vote_average").asDouble(0.0)
                            )
                    );
                }
            }
        }

        return lista;

    } catch (Exception e) {

        e.printStackTrace();

        return new ArrayList<>();
    }
}
        /**
         * Obtiene la información detallada de una película o serie desde TMDB.
         * HU-06: detalle de serie. HU-07: detalle de película.
         */
        public TmdbDetalle obtenerDetalle(int id, String tipo) {
                try {
                        boolean pelicula = "Película".equalsIgnoreCase(tipo)
                                || "movie".equalsIgnoreCase(tipo);

                        String endpoint = pelicula
                                ? "/movie/" + id + "?language=es-ES"
                                : "/tv/" + id + "?language=es-ES";

                        String respuesta = restClient.get()
                                .uri(baseUrl + endpoint)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                                .retrieve()
                                .body(String.class);

                        JsonNode detalle = objectMapper.readTree(respuesta);

                        List<String> generos = new ArrayList<>();
                        JsonNode generosNode = detalle.path("genres");
                        if (generosNode.isArray()) {
                                for (JsonNode genero : generosNode) {
                                        generos.add(genero.path("name").asString());
                                }
                        }

                        String fecha = pelicula
                                ? detalle.path("release_date").asString("")
                                : detalle.path("first_air_date").asString("");

                        Integer duracion = pelicula
                                ? (detalle.has("runtime") && !detalle.path("runtime").isNull()
                                        ? detalle.path("runtime").asInt() : null)
                                : null;

                        Integer temporadas = !pelicula
                                ? (detalle.has("number_of_seasons")
                                        ? detalle.path("number_of_seasons").asInt() : null)
                                : null;

                        String tituloDetalle = pelicula
                                ? detalle.path("title").asString("")
                                : detalle.path("name").asString("");

                        String sinopsis = detalle.path("overview").asString("");
                        Double calificacion = detalle.path("vote_average").asDouble(0.0);

                        return new TmdbDetalle(
                                tituloDetalle,
                                sinopsis,
                                fecha,
                                duracion,
                                temporadas,
                                calificacion,
                                generos
                        );

                } catch (Exception e) {
                        e.printStackTrace();
                        return null;
                }
        }

        /**
         * Obtiene el reparto principal de una película o serie desde TMDB.
         * HU-08: ver el reparto de un título.
         */
        public List<TmdbReparto> obtenerReparto(int id, String tipo) {
                try {
                        boolean pelicula = "Película".equalsIgnoreCase(tipo)
                                || "movie".equalsIgnoreCase(tipo);

                        String endpoint = pelicula
                                ? "/movie/" + id + "/credits?language=es-ES"
                                : "/tv/" + id + "/credits?language=es-ES";

                        String respuesta = restClient.get()
                                .uri(baseUrl + endpoint)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                                .retrieve()
                                .body(String.class);

                        JsonNode cast = objectMapper.readTree(respuesta).path("cast");
                        List<TmdbReparto> reparto = new ArrayList<>();

                        if (!cast.isArray()) {
                                return reparto;
                        }

                        int limite = Math.min(cast.size(), 8);
                        for (int i = 0; i < limite; i++) {
                                JsonNode actor = cast.get(i);

                                String foto = actor.path("profile_path").asString("");
                                String fotoUrl = foto.isBlank()
                                        ? null
                                        : "https://image.tmdb.org/t/p/w185" + foto;

                                reparto.add(new TmdbReparto(
                                        actor.path("name").asString("Actor sin nombre"),
                                        actor.path("character").asString("Personaje no disponible"),
                                        fotoUrl
                                ));
                        }

                        return reparto;

                } catch (Exception e) {
                        e.printStackTrace();
                        return new ArrayList<>();
                }
        }


        /**
         * Obtiene el tráiler de una película o serie desde TMDB.
         * Prioriza los tráileres oficiales publicados en YouTube.
         */


public String obtenerTrailer(int id, String tipo) {
    try {
        boolean pelicula = "Película".equalsIgnoreCase(tipo)
                || "Pelicula".equalsIgnoreCase(tipo)
                || "movie".equalsIgnoreCase(tipo);

        String endpoint = pelicula
                ? "/movie/" + id + "/videos?language=es-ES"
                : "/tv/" + id + "/videos?language=es-ES";

        String respuesta = restClient.get()
                .uri(baseUrl + endpoint)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .retrieve()
                .body(String.class);

        JsonNode videos = objectMapper.readTree(respuesta).path("results");

        if (!videos.isArray()) {
            return null;
        }

        for (JsonNode video : videos) {
            String site = video.path("site").asText();
            String type = video.path("type").asText();
            String key = video.path("key").asText();

            if ("YouTube".equalsIgnoreCase(site)
                    && "Trailer".equalsIgnoreCase(type)
                    && video.path("official").asBoolean(false)
                    && !key.isBlank()
                    && !"HgGMeCaMtq8".equals(key)) {

                return "https://www.youtube.com/embed/" + key;
            }
        }

        return null;

    } catch (Exception e) {
        System.err.println("Error al obtener tráiler: " + e.getMessage());
        return null;
    }
}




        public List<TmdbProveedor> obtenerPlataformasDisponibles(
                int id,
                String tipo) {

        try {

                List<TmdbProveedor> plataformasDisponibles = new ArrayList<>();

                String endpoint;

                if (tipo.equals("Película")) {
                endpoint = "/movie/" + id + "/watch/providers";
                } else {
                endpoint = "/tv/" + id + "/watch/providers";
                }

                String respuesta = restClient.get()
                        .uri(baseUrl + endpoint)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token
                        )
                        .header(
                                HttpHeaders.ACCEPT,
                                MediaType.APPLICATION_JSON_VALUE
                        )
                        .retrieve()
                        .body(String.class);

                JsonNode resultados =
                        objectMapper.readTree(respuesta)
                                .path("results")
                                .path("PE");

                JsonNode proveedores =
                        resultados.path("flatrate");

                if (!proveedores.isArray()) {
                return plataformasDisponibles;
                }

                List<Plataforma> plataformasBD =
                        plataformaRepository.findByActivaTrue();

                for (JsonNode proveedor : proveedores) {

                String nombreProveedor =
                        proveedor.path("provider_name").asString();

                for (Plataforma plataforma : plataformasBD) {

                        if (coincidenPlataformas(
                                nombreProveedor,
                                plataforma.getNombre())) {

                        plataformasDisponibles.add(
                                new TmdbProveedor(
                                        plataforma.getNombre(),
                                        plataforma.getLogo(),
                                        plataforma.getUrl()
                                )
                        );

                        break;
                        }
                }
                }

                return plataformasDisponibles;

        } catch (Exception e) {

                e.printStackTrace();

                return new ArrayList<>();
        }
        }
                private boolean coincidenPlataformas(
                        String nombreTmdb,
                        String nombreBD) {

                String tmdb = nombreTmdb
                        .toLowerCase()
                        .trim();

                String bd = nombreBD
                        .toLowerCase()
                        .trim();

                if (tmdb.equals(bd)) {
                        return true;
                }

                // Amazon Prime Video → Prime Video
                if (tmdb.contains("amazon prime") &&
                        bd.equals("prime video")) {

                        return true;
                }

                // Disney Plus / Disney+ → Disney+
                if ((tmdb.contains("disney plus") ||
                        tmdb.contains("disney+")) &&
                        bd.equals("disney+")) {

                        return true;
                }

                // HBO Max / Max → Max
                if ((tmdb.contains("hbo max") ||
                        tmdb.equals("max")) &&
                        bd.equals("max")) {

                        return true;
                }

                return false;
        }

                public List<TmdbResultado> filtrarPorPlataformas(
                List<TmdbResultado> resultados,
                List<Long> plataformasSeleccionadas) {

        try {

                if (plataformasSeleccionadas == null ||
                        plataformasSeleccionadas.isEmpty()) {

                return resultados;
                }

                List<Plataforma> plataformasBD =
                        plataformaRepository.findAllById(
                                plataformasSeleccionadas
                        );

                List<TmdbResultado> resultadosFiltrados =
                        new ArrayList<>();

                resultadosFiltrados = resultados
                        .parallelStream()
                        .filter(resultado -> {

                        List<TmdbProveedor> proveedores =
                                obtenerPlataformasDisponibles(
                                        resultado.getId(),
                                        resultado.getTipo()
                                );

                        return proveedores.stream()
                                .anyMatch(proveedor ->
                                        plataformasBD.stream()
                                                .anyMatch(plataforma ->
                                                        plataforma.getNombre()
                                                                .equalsIgnoreCase(
                                                                        proveedor.getNombre()
                                                                )
                                                )
                                );
                        })
                        .toList();

                return resultadosFiltrados;

        } catch (Exception e) {

                e.printStackTrace();

                return new ArrayList<>();
        }
        }

        public List<TmdbGenero> obtenerGeneros() {

        try {

                List<TmdbGenero> generos = new ArrayList<>();

                String respuestaPeliculas = restClient.get()
                        .uri(baseUrl + "/genre/movie/list?language=es-ES")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token
                        )
                        .header(
                                HttpHeaders.ACCEPT,
                                MediaType.APPLICATION_JSON_VALUE
                        )
                        .retrieve()
                        .body(String.class);

                JsonNode generosPeliculas =
                        objectMapper.readTree(respuestaPeliculas).get("genres");

        if (generosPeliculas != null) {

            for (JsonNode genero : generosPeliculas) {

                generos.add(
                        new TmdbGenero(
                                genero.path("id").asInt(),
                                genero.path("name").asString()
                        )
                );
            }
        }

        String respuestaSeries = restClient.get()
                .uri(baseUrl + "/genre/tv/list?language=es-ES")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .header(
                        HttpHeaders.ACCEPT,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .retrieve()
                .body(String.class);

        JsonNode generosSeries =
                objectMapper.readTree(respuestaSeries).get("genres");

        if (generosSeries != null) {

            for (JsonNode genero : generosSeries) {

                int id = genero.path("id").asInt();
                String nombre = genero.path("name").asString();

                boolean existe = generos.stream()
                        .anyMatch(g -> g.getId() == id);

                if (!existe) {
                    generos.add(
                            new TmdbGenero(id, nombre)
                    );
                }
            }
        }

        return generos;

    } catch (Exception e) {

        e.printStackTrace();
        return new ArrayList<>();
    }
}
}
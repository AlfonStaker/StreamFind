package com.streamfind.streamfind.model;

import jakarta.persistence.*;

@Entity
@Table(name = "favoritos")
public class Favorito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long usuarioId; // ID del usuario que guardó el favorito

    @Column(nullable = false)
    private int tmdbId; // ID de la película o serie en TMDB

    private String titulo;
    private String tipo; // "movie" o "tv"
    private String poster;

    public Favorito() {}

    public Favorito(Long usuarioId, int tmdbId, String titulo, String tipo, String poster) {
        this.usuarioId = usuarioId;
        this.tmdbId = tmdbId;
        this.titulo = titulo;
        this.tipo = tipo;
        this.poster = poster;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public int getTmdbId() { return tmdbId; }
    public void setTmdbId(int tmdbId) { this.tmdbId = tmdbId; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getPoster() { return poster; }
    public void setPoster(String poster) { this.poster = poster; }
}
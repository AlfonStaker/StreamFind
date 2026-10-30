package com.streamfind.streamfind.model;

import java.util.List;

public class TmdbResultado {

    private String titulo;
    private String tipo;
    private String anio;
    private String poster;
    private int id;
    private List<Integer> genreIds;
    private Double voteAverage;
    private Double popularidad;

    public TmdbResultado() {
    }

    public TmdbResultado(String titulo, String tipo, String anio, String poster, int id, List<Integer> genreIds) {
        this(titulo, tipo, anio, poster, id, genreIds, null);
    }

    public TmdbResultado(String titulo, String tipo, String anio, String poster, int id, List<Integer> genreIds, Double voteAverage) {
        this(titulo, tipo, anio, poster, id, genreIds, voteAverage, null);
    }

    public TmdbResultado(String titulo, String tipo, String anio, String poster, int id,
                         List<Integer> genreIds, Double voteAverage, Double popularidad) {
        this.titulo = titulo;
        this.tipo = tipo;
        this.anio = anio;
        this.poster = poster;
        this.id = id;
        this.genreIds = genreIds;
        this.voteAverage = voteAverage;
        this.popularidad = popularidad;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getAnio() { return anio; }
    public void setAnio(String anio) { this.anio = anio; }
    public String getPoster() { return poster; }
    public void setPoster(String poster) { this.poster = poster; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public List<Integer> getGenreIds() { return genreIds; }
    public void setGenreIds(List<Integer> genreIds) { this.genreIds = genreIds; }
    public Double getVoteAverage() { return voteAverage; }
    public void setVoteAverage(Double voteAverage) { this.voteAverage = voteAverage; }
    public Double getPopularidad() { return popularidad; }
    public void setPopularidad(Double popularidad) { this.popularidad = popularidad; }
}

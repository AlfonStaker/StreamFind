package com.streamfind.streamfind.model;

import java.util.List;

public class TmdbDetalle {

    private String titulo;
    private String sinopsis;
    private String fechaEstreno;
    private Integer duracion;
    private Integer temporadas;
    private Double calificacion;
    private List<String> generos;

    public TmdbDetalle() {
    }

    public TmdbDetalle(String titulo, String sinopsis, String fechaEstreno,
                       Integer duracion, Integer temporadas,
                       Double calificacion, List<String> generos) {
        this.titulo = titulo;
        this.sinopsis = sinopsis;
        this.fechaEstreno = fechaEstreno;
        this.duracion = duracion;
        this.temporadas = temporadas;
        this.calificacion = calificacion;
        this.generos = generos;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getSinopsis() { return sinopsis; }
    public void setSinopsis(String sinopsis) { this.sinopsis = sinopsis; }
    public String getFechaEstreno() { return fechaEstreno; }
    public void setFechaEstreno(String fechaEstreno) { this.fechaEstreno = fechaEstreno; }
    public Integer getDuracion() { return duracion; }
    public void setDuracion(Integer duracion) { this.duracion = duracion; }
    public Integer getTemporadas() { return temporadas; }
    public void setTemporadas(Integer temporadas) { this.temporadas = temporadas; }
    public Double getCalificacion() { return calificacion; }
    public void setCalificacion(Double calificacion) { this.calificacion = calificacion; }
    public List<String> getGeneros() { return generos; }
    public void setGeneros(List<String> generos) { this.generos = generos; }
}

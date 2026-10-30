package com.streamfind.streamfind.model;

public class TmdbGenero {

    private int id;
    private String nombre;

    public TmdbGenero() {
    }

    public TmdbGenero(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
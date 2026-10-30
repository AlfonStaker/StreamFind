package com.streamfind.streamfind.model;

public class TmdbReparto {

    private String nombre;
    private String personaje;
    private String foto;

    public TmdbReparto() {
    }

    public TmdbReparto(String nombre, String personaje, String foto) {
        this.nombre = nombre;
        this.personaje = personaje;
        this.foto = foto;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPersonaje() { return personaje; }
    public void setPersonaje(String personaje) { this.personaje = personaje; }
    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
}

package com.streamfind.streamfind.model;

public class TmdbProveedor {

    private String nombre;
    private String logo;
    private String url;

    public TmdbProveedor() {
    }

    public TmdbProveedor(String nombre, String logo, String url) {
        this.nombre = nombre;
        this.logo = logo;
        this.url = url;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
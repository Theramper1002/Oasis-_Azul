package com.oasisazul.model;

public class Destino {

    private int id;
    private String nombre;
    private String region;
    private String descripcion;
    private String categoria;
    private String temporada;
    private String imagen;

    public Destino() {
    }

    public Destino(int id, String nombre, String region, String descripcion, String categoria, String temporada, String imagen) {
        this.id = id;
        this.nombre = nombre;
        this.region = region;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.temporada = temporada;
        this.imagen = imagen;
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

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getTemporada() {
        return temporada;
    }

    public void setTemporada(String temporada) {
        this.temporada = temporada;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }
}

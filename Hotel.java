package com.oasisazul.model;

public class Hotel {

    private int id;
    private String nombre;
    private String ciudad;
    private String region;
    private String direccion;
    private String telefono;
    private String descripcion;
    private String imagen;

    public Hotel() {
    }

    public Hotel(int id, String nombre, String ciudad, String region, String direccion, String telefono, String descripcion, String imagen) {
        this.id = id;
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.region = region;
        this.direccion = direccion;
        this.telefono = telefono;
        this.descripcion = descripcion;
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

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }
}

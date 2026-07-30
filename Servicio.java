package com.oasisazul.model;

public class Servicio {

    private int id;
    private int hotelId;
    private String hotelNombre; // solo para lectura (join)
    private String nombre;
    private String descripcion;
    private String icono;

    public Servicio() {
    }

    public Servicio(int id, int hotelId, String nombre, String descripcion, String icono) {
        this.id = id;
        this.hotelId = hotelId;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.icono = icono;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getHotelId() {
        return hotelId;
    }

    public void setHotelId(int hotelId) {
        this.hotelId = hotelId;
    }

    public String getHotelNombre() {
        return hotelNombre;
    }

    public void setHotelNombre(String hotelNombre) {
        this.hotelNombre = hotelNombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getIcono() {
        return icono;
    }

    public void setIcono(String icono) {
        this.icono = icono;
    }
}

package com.oasisazul.model;

import java.math.BigDecimal;

public class Habitacion {

    private int id;
    private int hotelId;
    private String hotelNombre; // solo para lectura (join)
    private String tipo;
    private int capacidad;
    private int camas;
    private BigDecimal precio;
    private String descripcion;
    private String imagen;

    public Habitacion() {
    }

    public Habitacion(int id, int hotelId, String tipo, int capacidad, int camas, BigDecimal precio, String descripcion, String imagen) {
        this.id = id;
        this.hotelId = hotelId;
        this.tipo = tipo;
        this.capacidad = capacidad;
        this.camas = camas;
        this.precio = precio;
        this.descripcion = descripcion;
        this.imagen = imagen;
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public int getCamas() {
        return camas;
    }

    public void setCamas(int camas) {
        this.camas = camas;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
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

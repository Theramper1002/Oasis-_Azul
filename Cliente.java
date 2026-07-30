package com.oasisazul.model;

import java.time.LocalDateTime;

public class Cliente {

    private int id;
    private String nombre;
    private String email;
    private String password;
    private String pais;
    private String telefono;
    private LocalDateTime fechaAlta;

    public Cliente() {
    }

    public Cliente(int id, String nombre, String email, String password, String pais, String telefono, LocalDateTime fechaAlta) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.pais = pais;
        this.telefono = telefono;
        this.fechaAlta = fechaAlta;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public LocalDateTime getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDateTime fechaAlta) {
        this.fechaAlta = fechaAlta;
    }
}

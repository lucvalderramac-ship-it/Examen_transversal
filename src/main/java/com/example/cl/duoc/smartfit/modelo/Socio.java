package com.example.cl.duoc.smartfit.modelo;

public class Socio {
    private int idSocio;
    private String rut;
    private String nombreCompleto;
    private String email;
    private String telefono;

    public Socio() {
    }

    public Socio(int idSocio, String rut, String nombreCompleto, String email, String telefono) {
        this.idSocio = idSocio;
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.telefono = telefono;
    }

    public Socio(String rut, String nombreCompleto, String email, String telefono) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.telefono = telefono;
    }

    public int getIdSocio() {
        return idSocio;
    }

    public void setIdSocio(int idSocio) {
        this.idSocio = idSocio;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}

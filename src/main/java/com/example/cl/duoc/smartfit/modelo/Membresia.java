package com.example.cl.duoc.smartfit.modelo;

import java.time.LocalDate;

public abstract class Membresia implements Renovable {
    private String codigo;
    private String nombrePlan;
    private LocalDate fechaInicio;
    private int duracionMeses;
    private int tarifaBase;
    private String estado;
    private Socio socio;

    public Membresia() {
        this.estado = "Registrado";
    }

    public Membresia(String codigo, String nombrePlan, LocalDate fechaInicio, int duracionMeses, int tarifaBase, String estado, Socio socio) {
        this.codigo = codigo;
        this.nombrePlan = nombrePlan;
        this.fechaInicio = fechaInicio;
        this.duracionMeses = duracionMeses;
        this.tarifaBase = tarifaBase;
        this.estado = estado;
        this.socio = socio;
    }

    public abstract int calcularCostoTotal();

    public abstract String getTipoPlan();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombrePlan() {
        return nombrePlan;
    }

    public void setNombrePlan(String nombrePlan) {
        this.nombrePlan = nombrePlan;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        this.duracionMeses = duracionMeses;
    }

    public int getTarifaBase() {
        return tarifaBase;
    }

    public void setTarifaBase(int tarifaBase) {
        this.tarifaBase = tarifaBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }
}

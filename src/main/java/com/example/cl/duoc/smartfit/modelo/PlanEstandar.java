package com.example.cl.duoc.smartfit.modelo;

import java.time.LocalDate;

public class PlanEstandar extends Membresia {
    private int sesionesSemanales;
    private String modalidad;

    public PlanEstandar() {
        super();
    }

    public PlanEstandar(String codigo, String nombrePlan, LocalDate fechaInicio, int duracionMeses, int tarifaBase, String estado, Socio socio, int sesionesSemanales, String modalidad) {
        super(codigo, nombrePlan, fechaInicio, duracionMeses, tarifaBase, estado, socio);
        this.sesionesSemanales = sesionesSemanales;
        this.modalidad = modalidad;
    }

    @Override
    public int calcularCostoTotal() {
        int total = (getTarifaBase() * getDuracionMeses()) + (sesionesSemanales * 3000);
        if ("Hibrida".equalsIgnoreCase(modalidad)) {
            total += 15000;
        }
        return total;
    }

    @Override
    public String getTipoPlan() {
        return "ESTANDAR";
    }

    @Override
    public boolean puedeRenovarse() {
        return "Activo".equalsIgnoreCase(getEstado()) && getDuracionMeses() < 12;
    }

    public int getSesionesSemanales() {
        return sesionesSemanales;
    }

    public void setSesionesSemanales(int sesionesSemanales) {
        this.sesionesSemanales = sesionesSemanales;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }
}

package com.example.cl.duoc.smartfit.modelo;

import java.time.LocalDate;

public class PlanGuiado extends Membresia {
    private int horasAsesoria;
    private String enfoque;

    public PlanGuiado() {
        super();
    }

    public PlanGuiado(String codigo, String nombrePlan, LocalDate fechaInicio, int duracionMeses, int tarifaBase, String estado, Socio socio, int horasAsesoria, String enfoque) {
        super(codigo, nombrePlan, fechaInicio, duracionMeses, tarifaBase, estado, socio);
        this.horasAsesoria = horasAsesoria;
        this.enfoque = enfoque;
    }

    @Override
    public int calcularCostoTotal() {
        return (getTarifaBase() * getDuracionMeses()) + (horasAsesoria * 6000);
    }

    @Override
    public String getTipoPlan() {
        return "GUIADO";
    }

    @Override
    public boolean puedeRenovarse() {
        return "Activo".equalsIgnoreCase(getEstado()) && horasAsesoria >= 10;
    }

    public int getHorasAsesoria() {
        return horasAsesoria;
    }

    public void setHorasAsesoria(int horasAsesoria) {
        this.horasAsesoria = horasAsesoria;
    }

    public String getEnfoque() {
        return enfoque;
    }

    public void setEnfoque(String enfoque) {
        this.enfoque = enfoque;
    }
}

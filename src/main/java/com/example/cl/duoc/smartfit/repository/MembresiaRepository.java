package com.example.cl.duoc.smartfit.repository;

import com.example.cl.duoc.smartfit.dao.MembresiaDAO;
import com.example.cl.duoc.smartfit.modelo.Membresia;
import com.example.cl.duoc.smartfit.modelo.PlanEstandar;
import com.example.cl.duoc.smartfit.modelo.PlanGuiado;
import com.example.cl.duoc.smartfit.modelo.Validador;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MembresiaRepository {
    private MembresiaDAO membresiaDAO;
    private List<Membresia> membresias;

    public MembresiaRepository(MembresiaDAO membresiaDAO) {
        this.membresiaDAO = membresiaDAO;
        this.membresias = new ArrayList<>();
    }

    public List<Membresia> listarTodas() throws SQLException {
        this.membresias = membresiaDAO.listarTodas();
        return this.membresias;
    }

    public Membresia buscarPorCodigo(String codigo) throws SQLException {
        for (int i = 0; i < membresias.size(); i++) {
            Membresia m = membresias.get(i);
            if (m.getCodigo().equalsIgnoreCase(codigo)) {
                return m;
            }
        }
        return membresiaDAO.buscarPorCodigo(codigo);
    }

    public boolean registrar(Membresia membresia) throws SQLException {
        membresia.setEstado("Registrado");
        Validador.validarMembresia(membresia);

        if (buscarPorCodigo(membresia.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una membresia con el codigo " + membresia.getCodigo() + ".");
        }

        List<Membresia> actuales = listarTodas();

        int cantidadSocio = 0;
        int activosEstandar = 0;
        int activosGuiado = 0;

        for (int i = 0; i < actuales.size(); i++) {
            Membresia m = actuales.get(i);
            if (m.getSocio().getIdSocio() == membresia.getSocio().getIdSocio()) {
                cantidadSocio++;
            }
            if (!"Finalizado".equalsIgnoreCase(m.getEstado())) {
                if (m instanceof PlanEstandar) {
                    activosEstandar++;
                } else if (m instanceof PlanGuiado) {
                    activosGuiado++;
                }
            }
        }

        if (cantidadSocio >= 5) {
            throw new IllegalArgumentException("El socio ya alcanzo el limite maximo de 5 membresias.");
        }

        if (membresia instanceof PlanEstandar && activosEstandar >= 15) {
            throw new IllegalArgumentException("Se alcanzo la capacidad maxima de 15 membresias de Plan Estandar.");
        }

        if (membresia instanceof PlanGuiado && activosGuiado >= 10) {
            throw new IllegalArgumentException("Se alcanzo la capacidad maxima de 10 membresias de Plan Guiado.");
        }

        boolean guardado = membresiaDAO.guardar(membresia);
        if (guardado) {
            membresias.add(membresia);
        }
        return guardado;
    }

    public boolean actualizar(Membresia membresia) throws SQLException {
        Validador.validarMembresia(membresia);

        Membresia original = buscarPorCodigo(membresia.getCodigo());
        if (original == null) {
            throw new IllegalArgumentException("No se encontro la membresia con codigo " + membresia.getCodigo() + ".");
        }

        boolean actualizado = membresiaDAO.actualizar(membresia);
        if (actualizado) {
            listarTodas();
        }
        return actualizado;
    }

    public boolean eliminar(String codigo) throws SQLException {
        boolean eliminado = membresiaDAO.eliminar(codigo);
        if (eliminado) {
            for (int i = 0; i < membresias.size(); i++) {
                if (membresias.get(i).getCodigo().equalsIgnoreCase(codigo)) {
                    membresias.remove(i);
                    break;
                }
            }
        }
        return eliminado;
    }
}

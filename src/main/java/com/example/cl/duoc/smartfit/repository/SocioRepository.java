package com.example.cl.duoc.smartfit.repository;

import com.example.cl.duoc.smartfit.dao.SocioDAO;
import com.example.cl.duoc.smartfit.modelo.Socio;
import com.example.cl.duoc.smartfit.modelo.Validador;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioRepository {
    private SocioDAO socioDAO;
    private List<Socio> socios;

    public SocioRepository(SocioDAO socioDAO) {
        this.socioDAO = socioDAO;
        this.socios = new ArrayList<>();
    }

    public List<Socio> listarTodos() throws SQLException {
        this.socios = socioDAO.listarTodos();
        return this.socios;
    }

    public Socio buscarPorRut(String rut) throws SQLException {
        for (int i = 0; i < socios.size(); i++) {
            Socio s = socios.get(i);
            if (s.getRut().equalsIgnoreCase(rut)) {
                return s;
            }
        }
        return socioDAO.buscarPorRut(rut);
    }

    public Socio buscarPorId(int idSocio) throws SQLException {
        for (int i = 0; i < socios.size(); i++) {
            Socio s = socios.get(i);
            if (s.getIdSocio() == idSocio) {
                return s;
            }
        }
        return socioDAO.buscarPorId(idSocio);
    }

    public boolean registrar(Socio socio) throws SQLException {
        Validador.validarSocio(socio);

        Socio existente = buscarPorRut(socio.getRut());
        if (existente != null) {
            throw new IllegalArgumentException("Ya existe un socio registrado con el RUT " + socio.getRut() + ".");
        }

        boolean guardado = socioDAO.guardar(socio);
        if (guardado) {
            socios.add(socio);
        }
        return guardado;
    }
}

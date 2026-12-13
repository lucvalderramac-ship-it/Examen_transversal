package com.example.cl.duoc.smartfit.dao;

import com.example.cl.duoc.smartfit.modelo.Socio;
import java.sql.SQLException;
import java.util.List;

public interface SocioDAO {
    List<Socio> listarTodos() throws SQLException;
    Socio buscarPorRut(String rut) throws SQLException;
    Socio buscarPorId(int idSocio) throws SQLException;
    boolean guardar(Socio socio) throws SQLException;
}

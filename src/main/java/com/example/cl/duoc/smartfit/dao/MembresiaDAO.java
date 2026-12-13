package com.example.cl.duoc.smartfit.dao;

import com.example.cl.duoc.smartfit.modelo.Membresia;
import java.sql.SQLException;
import java.util.List;

public interface MembresiaDAO {
    List<Membresia> listarTodas() throws SQLException;
    Membresia buscarPorCodigo(String codigo) throws SQLException;
    boolean guardar(Membresia membresia) throws SQLException;
    boolean actualizar(Membresia membresia) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
}

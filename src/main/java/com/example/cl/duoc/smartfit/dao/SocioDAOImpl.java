package com.example.cl.duoc.smartfit.dao;

import com.example.cl.duoc.smartfit.conexion.Conexion;
import com.example.cl.duoc.smartfit.modelo.Socio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SocioDAOImpl implements SocioDAO {

    @Override
    public List<Socio> listarTodos() throws SQLException {
        List<Socio> lista = new ArrayList<>();
        String sql = "SELECT id_socio, rut, nombre_completo, email, telefono FROM socio";

        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Socio socio = new Socio(
                        rs.getInt("id_socio"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("email"),
                        rs.getString("telefono")
                );
                lista.add(socio);
            }
        }
        return lista;
    }

    @Override
    public Socio buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT id_socio, rut, nombre_completo, email, telefono FROM socio WHERE rut = ?";

        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Socio(
                            rs.getInt("id_socio"),
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("email"),
                            rs.getString("telefono")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public Socio buscarPorId(int idSocio) throws SQLException {
        String sql = "SELECT id_socio, rut, nombre_completo, email, telefono FROM socio WHERE id_socio = ?";

        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idSocio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Socio(
                            rs.getInt("id_socio"),
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("email"),
                            rs.getString("telefono")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public boolean guardar(Socio socio) throws SQLException {
        String sql = "INSERT INTO socio (rut, nombre_completo, email, telefono) VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getEmail());
            ps.setString(4, socio.getTelefono());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        socio.setIdSocio(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }
}
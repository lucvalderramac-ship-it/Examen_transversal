package com.example.cl.duoc.smartfit.dao;

import com.example.cl.duoc.smartfit.conexion.Conexion;
import com.example.cl.duoc.smartfit.modelo.Membresia;
import com.example.cl.duoc.smartfit.modelo.PlanEstandar;
import com.example.cl.duoc.smartfit.modelo.PlanGuiado;
import com.example.cl.duoc.smartfit.modelo.Socio;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MembresiaDAOImpl implements MembresiaDAO {

    private Membresia construirMembresia(ResultSet rs) throws SQLException {
        Socio socio = new Socio(
                rs.getInt("id_socio"),
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("email"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String tipoPlan = rs.getString("tipo_plan");
        String nombrePlan = rs.getString("nombre_plan");
        LocalDate fechaInicio = rs.getDate("fecha_inicio").toLocalDate();
        int duracionMeses = rs.getInt("duracion_meses");
        int tarifaBase = rs.getInt("tarifa_base");
        String estado = rs.getString("estado");

        if ("ESTANDAR".equalsIgnoreCase(tipoPlan)) {
            int sesiones = rs.getInt("sesiones_semanales");
            String modalidad = rs.getString("modalidad");
            return new PlanEstandar(codigo, nombrePlan, fechaInicio, duracionMeses, tarifaBase, estado, socio, sesiones, modalidad);
        } else {
            int horas = rs.getInt("horas_asesoria");
            String enfoque = rs.getString("enfoque");
            return new PlanGuiado(codigo, nombrePlan, fechaInicio, duracionMeses, tarifaBase, estado, socio, horas, enfoque);
        }
    }

    @Override
    public List<Membresia> listarTodas() throws SQLException {
        List<Membresia> lista = new ArrayList<>();
        String sql = "SELECT m.codigo, m.tipo_plan, m.nombre_plan, m.fecha_inicio, m.duracion_meses, m.tarifa_base, m.estado, " +
                "s.id_socio, s.rut, s.nombre_completo, s.email, s.telefono, " +
                "pe.sesiones_semanales, pe.modalidad, " +
                "pg.horas_asesoria, pg.enfoque " +
                "FROM membresia m " +
                "JOIN socio s ON m.id_socio = s.id_socio " +
                "LEFT JOIN plan_estandar pe ON m.codigo = pe.codigo " +
                "LEFT JOIN plan_guiado pg ON m.codigo = pg.codigo";

        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(construirMembresia(rs));
            }
        }
        return lista;
    }

    @Override
    public Membresia buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT m.codigo, m.tipo_plan, m.nombre_plan, m.fecha_inicio, m.duracion_meses, m.tarifa_base, m.estado, " +
                "s.id_socio, s.rut, s.nombre_completo, s.email, s.telefono, " +
                "pe.sesiones_semanales, pe.modalidad, " +
                "pg.horas_asesoria, pg.enfoque " +
                "FROM membresia m " +
                "JOIN socio s ON m.id_socio = s.id_socio " +
                "LEFT JOIN plan_estandar pe ON m.codigo = pe.codigo " +
                "LEFT JOIN plan_guiado pg ON m.codigo = pg.codigo " +
                "WHERE m.codigo = ?";

        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construirMembresia(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean guardar(Membresia membresia) throws SQLException {
        String sqlMembresia = "INSERT INTO membresia (codigo, id_socio, tipo_plan, nombre_plan, fecha_inicio, duracion_meses, tarifa_base, estado) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexion.conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlMembresia)) {
                ps.setString(1, membresia.getCodigo());
                ps.setInt(2, membresia.getSocio().getIdSocio());
                ps.setString(3, membresia.getTipoPlan());
                ps.setString(4, membresia.getNombrePlan());
                ps.setDate(5, Date.valueOf(membresia.getFechaInicio()));
                ps.setInt(6, membresia.getDuracionMeses());
                ps.setInt(7, membresia.getTarifaBase());
                ps.setString(8, membresia.getEstado());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    conn.rollback();
                    return false;
                }
            }

            if (membresia instanceof PlanEstandar) {
                PlanEstandar pe = (PlanEstandar) membresia;
                String sqlHija = "INSERT INTO plan_estandar (codigo, sesiones_semanales, modalidad) VALUES (?, ?, ?)";
                try (PreparedStatement psHija = conn.prepareStatement(sqlHija)) {
                    psHija.setString(1, pe.getCodigo());
                    psHija.setInt(2, pe.getSesionesSemanales());
                    psHija.setString(3, pe.getModalidad());
                    psHija.executeUpdate();
                }
            } else if (membresia instanceof PlanGuiado) {
                PlanGuiado pg = (PlanGuiado) membresia;
                String sqlHija = "INSERT INTO plan_guiado (codigo, horas_asesoria, enfoque) VALUES (?, ?, ?)";
                try (PreparedStatement psHija = conn.prepareStatement(sqlHija)) {
                    psHija.setString(1, pg.getCodigo());
                    psHija.setInt(2, pg.getHorasAsesoria());
                    psHija.setString(3, pg.getEnfoque());
                    psHija.executeUpdate();
                }
            }

            conn.commit();
            return true;
        }
    }

    @Override
    public boolean actualizar(Membresia membresia) throws SQLException {
        String sqlMembresia = "UPDATE membresia SET id_socio = ?, tipo_plan = ?, nombre_plan = ?, fecha_inicio = ?, " +
                "duracion_meses = ?, tarifa_base = ?, estado = ? WHERE codigo = ?";

        try (Connection conn = Conexion.conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlMembresia)) {
                ps.setInt(1, membresia.getSocio().getIdSocio());
                ps.setString(2, membresia.getTipoPlan());
                ps.setString(3, membresia.getNombrePlan());
                ps.setDate(4, Date.valueOf(membresia.getFechaInicio()));
                ps.setInt(5, membresia.getDuracionMeses());
                ps.setInt(6, membresia.getTarifaBase());
                ps.setString(7, membresia.getEstado());
                ps.setString(8, membresia.getCodigo());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement psDel1 = conn.prepareStatement("DELETE FROM plan_estandar WHERE codigo = ?");
                 PreparedStatement psDel2 = conn.prepareStatement("DELETE FROM plan_guiado WHERE codigo = ?")) {
                psDel1.setString(1, membresia.getCodigo());
                psDel1.executeUpdate();
                psDel2.setString(1, membresia.getCodigo());
                psDel2.executeUpdate();
            }

            if (membresia instanceof PlanEstandar) {
                PlanEstandar pe = (PlanEstandar) membresia;
                String sqlHija = "INSERT INTO plan_estandar (codigo, sesiones_semanales, modalidad) VALUES (?, ?, ?)";
                try (PreparedStatement psHija = conn.prepareStatement(sqlHija)) {
                    psHija.setString(1, pe.getCodigo());
                    psHija.setInt(2, pe.getSesionesSemanales());
                    psHija.setString(3, pe.getModalidad());
                    psHija.executeUpdate();
                }
            } else if (membresia instanceof PlanGuiado) {
                PlanGuiado pg = (PlanGuiado) membresia;
                String sqlHija = "INSERT INTO plan_guiado (codigo, horas_asesoria, enfoque) VALUES (?, ?, ?)";
                try (PreparedStatement psHija = conn.prepareStatement(sqlHija)) {
                    psHija.setString(1, pg.getCodigo());
                    psHija.setInt(2, pg.getHorasAsesoria());
                    psHija.setString(3, pg.getEnfoque());
                    psHija.executeUpdate();
                }
            }

            conn.commit();
            return true;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        try (Connection conn = Conexion.conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM plan_estandar WHERE codigo = ?");
                 PreparedStatement ps2 = conn.prepareStatement("DELETE FROM plan_guiado WHERE codigo = ?");
                 PreparedStatement ps3 = conn.prepareStatement("DELETE FROM membresia WHERE codigo = ?")) {

                ps1.setString(1, codigo);
                ps1.executeUpdate();

                ps2.setString(1, codigo);
                ps2.executeUpdate();

                ps3.setString(1, codigo);
                int filas = ps3.executeUpdate();

                if (filas > 0) {
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            }
        }
    }
}
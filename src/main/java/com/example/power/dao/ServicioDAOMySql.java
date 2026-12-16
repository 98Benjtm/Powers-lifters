package com.example.power.dao;

import com.example.power.model.ClaseGrupal;
import com.example.power.model.EntrenamientoPersonal;
import com.example.power.model.EvaluacionNutricional;
import com.example.power.model.ServicioContratado;
import com.example.power.model.Socio;
import com.example.power.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ServicioDAOMySql implements ServicioDAO {

    @Override
    public boolean guardar(ServicioContratado servicio) {
        String sql = "INSERT INTO servicio "
                + "(codigo, tipo, nombre_servicio, duracion_semanas, horario_preferente, estado, rut_socio, "
                + "cupo, disciplina, sesiones_semana, nivel, controles, tipo_plan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (Connection conn = ConexionBD.obtenerConexion();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, servicio.getCodigo());
                ps.setString(2, obtenerCodigoTipo(servicio));
                ps.setString(3, servicio.getNombreServicio());
                ps.setInt(4, servicio.getDuracionSemanas());
                ps.setString(5, servicio.getHorarioPreferente());
                ps.setString(6, servicio.getEstado());
                ps.setString(7, servicio.getSocio().getRut());
                cargarParametrosSubtipo(ps, servicio, 8);

                return ps.executeUpdate() > 0;

            } catch (SQLException e) {
                throw new RuntimeException("Error al guardar servicio: " + e.getMessage(), e);

        }

    }

    @Override
    public List<ServicioContratado> listarTodos() {
        List<ServicioContratado> lista = new ArrayList<>();
        String sql = "SELECT s.*, so.nombre_completo, so.telefono "
                + "FROM servicio s "
                + "INNER JOIN socio so ON s.rut_socio = so.rut "
                + "ORDER BY s.codigo";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearServicio(rs));
            }
            return lista;

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar servicios: " + e.getMessage(), e);
        }
    }

    @Override
    public ServicioContratado buscarPorCodigo(String codigo) {
        String sql = "SELECT s.*, so.nombre_completo, so.telefono "
                + "FROM servicio s "
                + "INNER JOIN socio so ON s.rut_socio = so.rut "
                + "WHERE s.codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()) {
                    return mapearServicio(rs);
                }
            }
            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar servicio: " + e.getMessage(), e);
        }


    }

    @Override
    public boolean actualizar(ServicioContratado servicio) {
        String sql = "UPDATE servicio SET "
                + "tipo = ?, nombre_servicio = ?, duracion_semanas = ?, horario_preferente = ?, "
                + "estado = ?, rut_socio = ?, cupo = ?, disciplina = ?, sesiones_semana = ?, "
                + "nivel = ?, controles = ?, tipo_plan = ? "
                + "WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
        PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, obtenerCodigoTipo(servicio));
            ps.setString(2, servicio.getNombreServicio());
            ps.setInt(3, servicio.getDuracionSemanas());
            ps.setString(4, servicio.getHorarioPreferente());
            ps.setString(5, servicio.getEstado());
            ps.setString(6, servicio.getSocio().getRut());
            cargarParametrosSubtipo(ps, servicio, 7);
            ps.setString(13, servicio.getCodigo());

            return ps.executeUpdate() > 0;

        } catch (SQLException e){
            throw new RuntimeException("Error al actualizar servicio: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM servicio WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar servicio: " + e.getMessage(), e);
        }
    }

    private String obtenerCodigoTipo(ServicioContratado servicio) {
        if (servicio instanceof ClaseGrupal) {
            return "CG";
        } else if (servicio instanceof EntrenamientoPersonal) {
            return "EP";
        } else if (servicio instanceof EvaluacionNutricional) {
            return "EN";
        }
        throw new IllegalArgumentException("Servicio no encontrado");
    }

    private void cargarParametrosSubtipo(PreparedStatement ps, ServicioContratado servicio, int inicio)throws SQLException {
        ps.setNull(inicio, Types.INTEGER);
        ps.setNull(inicio + 1, Types.VARCHAR);
        ps.setNull(inicio + 2, Types.INTEGER);
        ps.setNull(inicio + 3, Types.VARCHAR);
        ps.setNull(inicio + 4, Types.INTEGER);
        ps.setNull(inicio + 5, Types.VARCHAR);

        if (servicio instanceof ClaseGrupal cg) {
            ps.setInt(inicio, cg.getCupo());
            ps.setString(inicio + 1, cg.getDisciplina());
        } else if (servicio instanceof EntrenamientoPersonal ep) {
            ps.setInt(inicio + 2, ep.getSesionPorSemana());
            ps.setString(inicio + 3, ep.getNivel());
        } else if (servicio instanceof EvaluacionNutricional en) {
            ps.setInt(inicio + 4, en.getCantidadControles());
            ps.setString(inicio + 5, en.getTipoPlan());
        }

    }

    private ServicioContratado mapearServicio(ResultSet rs) throws SQLException {
        Socio socio = new Socio(
                rs.getString("rut_socio"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String nombre = rs.getString("nombre_servicio");
        int semanas = rs.getInt("duracion_semanas");
        String horario = rs.getString("horario_preferente");
        String estado = rs.getString("estado");

        ServicioContratado servicio;
        if ("CG".equalsIgnoreCase(tipo)) {
            servicio = new ClaseGrupal(
                    codigo, nombre, semanas, horario, socio,
                    rs.getInt("cupo"), rs.getString("disciplina")
            );
        } else if ("EP".equalsIgnoreCase(tipo)) {
            servicio = new EntrenamientoPersonal(
                    codigo, nombre, semanas, horario, socio,
                    rs.getInt("sesiones_semana"), rs.getString("nivel")
            );
        } else {
            servicio = new EvaluacionNutricional(
                    codigo, nombre, semanas, horario, socio,
                    rs.getInt("controles"), rs.getString("tipo_plan")
            );
        }

        servicio.setEstado(estado);
        return servicio;
    }
}




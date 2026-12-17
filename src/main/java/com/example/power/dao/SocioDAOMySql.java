package com.example.power.dao;

import com.example.power.model.Socio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioDAOMySql implements SocioDAO {

    @Override
    public boolean guardar(Socio socio) {
        String sql = "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el socio: " + e.getMessage(), e);
        }
    }

    @Override
    public Socio buscarPorRut(String rut) {
        String sql = "SELECT rut, nombre_completo, telefono FROM socio WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Socio(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                }
            }
            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el socio: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Socio> listarTodos() {
        List<Socio> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM socio ORDER BY nombre_completo";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Socio(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }
            return lista;

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar socios en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean actualizar(Socio socio) {
        String sql = "UPDATE socio SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, socio.getNombreCompleto());
            ps.setString(2, socio.getTelefono());
            ps.setString(3, socio.getRut());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el socio: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String rut) {
        String sql = "DELETE FROM socio WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar el socio: " + e.getMessage(), e);
        }
    }
}
package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.AbonoCuenta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AbonoCuentaDAO {

    // Guarda un nuevo abono en la base de datos
    public boolean guardarAbono(AbonoCuenta abono) {
        String sql = "INSERT INTO abonocuenta (id_cuenta, monto, fecha, descripcion) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, abono.getIdCuenta());
            stmt.setBigDecimal(2, abono.getMonto());
            stmt.setDate(3, abono.getFecha() != null ? Date.valueOf(abono.getFecha()) : null);
            stmt.setString(4, abono.getDescripcion());

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        abono.setId(generatedKeys.getInt(1));
                    }
                }
            }

            return rows > 0;

        } catch (SQLException e) {
            System.err.println("Error al guardar abono: " + e.getMessage());
            return false;
        }
    }

    // Devuelve una lista de todos los abonos
    public List<AbonoCuenta> obtenerTodosAbonos() {
        List<AbonoCuenta> lista = new ArrayList<>();
        String sql = "SELECT id, id_cuenta, monto, fecha, descripcion FROM abonocuenta";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                AbonoCuenta abono = new AbonoCuenta(
                        rs.getInt("id"),
                        rs.getInt("id_cuenta"),
                        rs.getBigDecimal("monto"),
                        rs.getDate("fecha") != null ? rs.getDate("fecha").toLocalDate() : null,
                        rs.getString("descripcion")
                );
                lista.add(abono);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener todos los abonos: " + e.getMessage());
        }

        return lista;
    }

    // Actualiza un abono existente
    public boolean actualizarAbono(AbonoCuenta abono) {
        String sql = "UPDATE abonocuenta SET id_cuenta = ?, monto = ?, fecha = ?, descripcion = ? WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, abono.getIdCuenta());
            stmt.setBigDecimal(2, abono.getMonto());
            stmt.setDate(3, abono.getFecha() != null ? Date.valueOf(abono.getFecha()) : null);
            stmt.setString(4, abono.getDescripcion());
            stmt.setInt(5, abono.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar abono: " + e.getMessage());
            return false;
        }
    }

    // Elimina un abono por su ID
    public boolean eliminarAbono(int id) {
        String sql = "DELETE FROM abonocuenta WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar abono: " + e.getMessage());
            return false;
        }
    }

    // Obtiene un abono por su ID
    public AbonoCuenta obtenerAbonoPorId(int id) {
        String sql = "SELECT * FROM abonocuenta WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new AbonoCuenta(
                        rs.getInt("id"),
                        rs.getInt("id_cuenta"),
                        rs.getBigDecimal("monto"),
                        rs.getDate("fecha") != null ? rs.getDate("fecha").toLocalDate() : null,
                        rs.getString("descripcion")
                );
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener abono por ID: " + e.getMessage());
        }

        return null;
    }
}

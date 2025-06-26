package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.AbonoCuenta;
import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AbonoCuentaDAO {

    // Método para obtener todos los abonos
    public List<AbonoCuenta> obtenerTodosAbonos() {
        List<AbonoCuenta> abonos = new ArrayList<>();
        String sql = "SELECT id, id_cuenta, monto, fecha, descripcion FROM abonocuenta";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                AbonoCuenta abono = new AbonoCuenta();
                abono.setId(rs.getInt("id"));
                abono.setIdCuenta(rs.getInt("id_cuenta"));
                abono.setMonto(rs.getBigDecimal("monto"));

                // Conversión de java.sql.Date a LocalDate
                Date fechaSQL = rs.getDate("fecha");
                abono.setFecha(fechaSQL != null ? fechaSQL.toLocalDate() : null);

                abono.setDescripcion(rs.getString("descripcion"));
                abonos.add(abono);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return abonos;
    }

    // Método para guardar un nuevo abono
    public boolean guardarAbono(AbonoCuenta abono) {
        String sql = "INSERT INTO abonocuenta (id_cuenta, monto, fecha, descripcion) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, abono.getIdCuenta());
            stmt.setBigDecimal(2, abono.getMonto());

            // Conversión de LocalDate a java.sql.Date
            if (abono.getFecha() != null) {
                stmt.setDate(3, java.sql.Date.valueOf(abono.getFecha()));
            } else {
                stmt.setNull(3, Types.DATE);
            }

            stmt.setString(4, abono.getDescripcion());

            int affectedRows = stmt.executeUpdate();

            // Obtener el ID generado
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        abono.setId(generatedKeys.getInt(1));
                    }
                }
            }

            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Método para actualizar un abono existente
    public boolean actualizarAbono(AbonoCuenta abono) {
        String sql = "UPDATE abonocuenta SET id_cuenta = ?, monto = ?, fecha = ?, descripcion = ? WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, abono.getIdCuenta());
            stmt.setBigDecimal(2, abono.getMonto());

            // Conversión de LocalDate a java.sql.Date
            if (abono.getFecha() != null) {
                stmt.setDate(3, java.sql.Date.valueOf(abono.getFecha()));
            } else {
                stmt.setNull(3, Types.DATE);
            }

            stmt.setString(4, abono.getDescripcion());
            stmt.setInt(5, abono.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Método para eliminar un abono
    public boolean eliminarAbono(int id) {
        String sql = "DELETE FROM abonocuenta WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Método para obtener un abono por su ID
    public AbonoCuenta obtenerAbonoPorId(int id) {
        String sql = "SELECT id, id_cuenta, monto, fecha, descripcion FROM abonocuenta WHERE id = ?";
        AbonoCuenta abono = null;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                abono = new AbonoCuenta();
                abono.setId(rs.getInt("id"));
                abono.setIdCuenta(rs.getInt("id_cuenta"));
                abono.setMonto(rs.getBigDecimal("monto"));

                // Conversión de java.sql.Date a LocalDate
                Date fechaSQL = rs.getDate("fecha");
                abono.setFecha(fechaSQL != null ? fechaSQL.toLocalDate() : null);

                abono.setDescripcion(rs.getString("descripcion"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return abono;
    }
}
package com.minimarket.app.dao;

import com.minimarket.app.modelo.Cuenta;
import  com.minimarket.app.config.ConexionDB;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CuentaDAO {

    // Método para obtener todas las cuentas
    public List<Cuenta> obtenerTodasLasCuentas() {
        List<Cuenta> cuentas = new ArrayList<>();
        String sql = "SELECT * FROM cuenta";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                cuentas.add(new Cuenta(
                        rs.getInt("idCuenta"),
                        rs.getString("nombreTitular"),
                        rs.getBigDecimal("saldo")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cuentas;
    }

    // Método para obtener una cuenta por ID
    public Cuenta obtenerCuentaPorId(int idCuenta) {
        String sql = "SELECT * FROM cuenta WHERE idCuenta = ?";
        Cuenta cuenta = null;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idCuenta);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                cuenta = new Cuenta(
                        rs.getInt("idCuenta"),
                        rs.getString("nombreTitular"),
                        rs.getBigDecimal("saldo")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cuenta;
    }

    // Método para insertar una nueva cuenta
    public boolean insertarCuenta(Cuenta cuenta) {
        String sql = "INSERT INTO cuenta (nombreTitular, saldo) VALUES (?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, cuenta.getNombreTitular());
            stmt.setBigDecimal(2, cuenta.getSaldo());

            int filasAfectadas = stmt.executeUpdate();
            if (filasAfectadas > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    cuenta.setIdCuenta(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Método para actualizar una cuenta
    public boolean actualizarCuenta(Cuenta cuenta) {
        String sql = "UPDATE cuenta SET nombreTitular = ?, saldo = ? WHERE idCuenta = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cuenta.getNombreTitular());
            stmt.setBigDecimal(2, cuenta.getSaldo());
            stmt.setInt(3, cuenta.getIdCuenta());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Método para eliminar una cuenta por ID
    public boolean eliminarCuenta(int idCuenta) {
        String sql = "DELETE FROM cuenta WHERE idCuenta = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idCuenta);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Cuenta;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;

public class CuentaDAO {

    // Obtener cuenta por ID de cliente con conexión propia
    public Cuenta obtenerCuentaPorClienteId(int clienteId) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return obtenerCuentaPorClienteId(clienteId, conn);
        } catch (SQLException e) {
            System.err.println("Error al obtener cuenta por cliente ID: " + e.getMessage());
            return null;
        }
    }

    // Obtener cuenta por ID de cliente usando conexión externa
    public Cuenta obtenerCuentaPorClienteId(int clienteId, Connection conn) {
        String sql = "SELECT * FROM cuenta WHERE cliente_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clienteId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCuenta(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener cuenta por cliente ID (con conexión externa): " + e.getMessage());
        }
        return null;
    }

    // Obtener cuenta por identificación del cliente
    public Cuenta obtenerCuentaPorIdentificacionCliente(String identificacion) {
        String sql = "SELECT c.id_cuenta, c.cliente_id, c.saldo, c.permitido_credito, c.fecha_actualizacion " +
                "FROM cuenta c " +
                "JOIN clientes cli ON c.cliente_id = cli.id " +
                "WHERE cli.identificacion = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, identificacion);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCuenta(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener cuenta por identificación: " + e.getMessage());
        }
        return null;
    }

    // Actualizar saldo de la cuenta con conexión propia
    public boolean actualizarSaldo(int idCuenta, BigDecimal nuevoSaldo) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return actualizarSaldo(idCuenta, nuevoSaldo, conn);
        } catch (SQLException e) {
            System.err.println("Error al actualizar saldo: " + e.getMessage());
            return false;
        }
    }

    // Actualizar saldo usando conexión externa
    public boolean actualizarSaldo(int idCuenta, BigDecimal nuevoSaldo, Connection conn) {
        String sql = "UPDATE cuenta SET saldo = ?, fecha_actualizacion = ? WHERE id_cuenta = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, nuevoSaldo);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(3, idCuenta);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar saldo (con conexión externa): " + e.getMessage());
        }
        return false;
    }

    // Crear cuenta con conexión externa
    public boolean crearCuenta(Cuenta cuenta, Connection conn) {
        String sql = "INSERT INTO cuenta (cliente_id, saldo, permitido_credito, fecha_actualizacion) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cuenta.getClienteId());
            stmt.setBigDecimal(2, cuenta.getSaldo() != null ? cuenta.getSaldo() : BigDecimal.ZERO);
            stmt.setBoolean(3, cuenta.isPermitidoCredito());
            stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al crear cuenta (con conexión externa): " + e.getMessage());
        }
        return false;
    }

    // 🔹 NUEVO método: crear cuenta con conexión propia (el que usa tu FacturaController)
    public boolean crearCuenta(Cuenta cuenta) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return crearCuenta(cuenta, conn);
        } catch (SQLException e) {
            System.err.println("Error al crear cuenta: " + e.getMessage());
            return false;
        }
    }

    // Obtener cuenta por ID de cuenta
    public Cuenta obtenerPorId(int idCuenta) {
        String sql = "SELECT * FROM cuenta WHERE id_cuenta = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCuenta);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCuenta(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener cuenta por ID: " + e.getMessage());
        }
        return null;
    }

    // Mapear ResultSet a objeto Cuenta
    private Cuenta mapearCuenta(ResultSet rs) throws SQLException {
        Cuenta cuenta = new Cuenta();
        cuenta.setIdCuenta(rs.getInt("id_cuenta"));
        cuenta.setClienteId(rs.getInt("cliente_id"));
        cuenta.setSaldo(rs.getBigDecimal("saldo"));
        cuenta.setPermitidoCredito(rs.getBoolean("permitido_credito"));
        cuenta.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion").toLocalDateTime());
        return cuenta;
    }
}

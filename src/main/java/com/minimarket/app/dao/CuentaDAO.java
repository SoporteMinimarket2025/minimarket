package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Cuenta;
import com.minimarket.app.modelo.Cliente;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;

/**
 * DAO Cuenta preparado para operaciones dentro de transacción:
 * - crearCuenta(cuenta, conn)
 * - actualizarSaldo(idCuenta, nuevoSaldo, conn)
 * - obtenerCuentaPorClienteId(clienteId, conn)
 *
 * Mantén los métodos "sin conn" solo para operaciones independientes fuera de ventas.
 */
public class CuentaDAO {

    private final ClienteDAO clienteDAO = new ClienteDAO();

    public Cuenta obtenerCuentaPorClienteId(int clienteId, Connection conn) {
        String sql = "SELECT * FROM cuenta WHERE cliente_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clienteId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapearCuenta(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error obtenerCuentaPorClienteId: " + e.getMessage());
        }
        return null;
    }

    public boolean crearCuenta(Cuenta cuenta, Connection conn) {
        String sql = "INSERT INTO cuenta (cliente_id, saldo, permitido_credito, fecha_actualizacion) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, cuenta.getClienteId());
            stmt.setBigDecimal(2, cuenta.getSaldo() != null ? cuenta.getSaldo() : BigDecimal.ZERO);
            stmt.setBoolean(3, cuenta.isPermitidoCredito());
            stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));

            if (stmt.executeUpdate() > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) cuenta.setIdCuenta(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error crearCuenta: " + e.getMessage());
        }
        return false;
    }

    public boolean actualizarSaldo(int idCuenta, BigDecimal nuevoSaldo, Connection conn) {
        String sql = "UPDATE cuenta SET saldo = ?, fecha_actualizacion = ? WHERE id_cuenta = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, nuevoSaldo);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(3, idCuenta);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error actualizarSaldo: " + e.getMessage());
            return false;
        }
    }

    // Métodos con conexión propia (para uso fuera de transacciones)
    public Cuenta obtenerCuentaPorClienteId(int clienteId) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return obtenerCuentaPorClienteId(clienteId, conn);
        } catch (SQLException e) {
            System.err.println("Error al obtener cuenta por cliente: " + e.getMessage());
            return null;
        }
    }

    public boolean crearCuenta(Cuenta cuenta) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return crearCuenta(cuenta, conn);
        } catch (SQLException e) {
            System.err.println("Error al crear cuenta: " + e.getMessage());
            return false;
        }
    }

    private Cuenta mapearCuenta(ResultSet rs) throws SQLException {
        Cuenta cuenta = new Cuenta();
        cuenta.setIdCuenta(rs.getInt("id_cuenta"));
        cuenta.setClienteId(rs.getInt("cliente_id"));
        cuenta.setSaldo(rs.getBigDecimal("saldo"));
        cuenta.setPermitidoCredito(rs.getBoolean("permitido_credito"));
        Timestamp ts = rs.getTimestamp("fecha_actualizacion");
        if (ts != null) cuenta.setFechaActualizacion(ts.toLocalDateTime());
        return cuenta;
    }
    /**
     * Obtiene la cuenta asociada a un cliente usando su cédula.
     * Se hace JOIN con la tabla cliente para buscar por identificación.
     */
    public Cuenta obtenerCuentaPorIdentificacionCliente(String identificacion) {

        String sql = """
        SELECT c.*
        FROM cuenta c
        INNER JOIN clientes cl ON c.cliente_id = cl.id
        WHERE cl.identificacion = ?
    """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, identificacion);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCuenta(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error obtenerCuentaPorIdentificacionCliente: " + e.getMessage());
        }

        return null;
    }
    /**
     * Actualiza saldo sin necesidad de pasar conexión manualmente.
     * Ideal para operaciones simples fuera de transacciones.
     */
    public boolean actualizarSaldo(int idCuenta, BigDecimal nuevoSaldo) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return actualizarSaldo(idCuenta, nuevoSaldo, conn);
        } catch (SQLException e) {
            System.err.println("Error actualizarSaldo (simple): " + e.getMessage());
            return false;
        }
    }


}

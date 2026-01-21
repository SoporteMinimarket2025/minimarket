package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.MovimientoCuenta;
import com.minimarket.app.modelo.TipoMovimiento;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO encargado de gestionar los movimientos de cuenta.
 * Funciona tanto dentro como fuera de transacciones.
 */
public class MovimientoCuentaDAO {

    /**
     * --------------------------------------------------------------
     * INSERTAR MOVIMIENTO (usa una conexión existente)
     * --------------------------------------------------------------
     * Este método debe usarse cuando se está realizando una venta a crédito
     * dentro de una transacción junto con CuentaDAO.
     */
    public boolean registrarMovimiento(MovimientoCuenta mov, Connection conn) {

        String sql = """
            INSERT INTO movimiento_cuenta 
            (cuenta_id, tipo, origen, monto, fecha, observacion)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mov.getCuentaId());
            stmt.setString(2, mov.getTipo().name());
            stmt.setString(3, mov.getOrigen());
            stmt.setBigDecimal(4, mov.getMonto());
            stmt.setTimestamp(5, Timestamp.valueOf(mov.getFecha()));
            stmt.setString(6, mov.getObservacion());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error registrarMovimiento: " + e.getMessage());
            return false;
        }
    }

    /**
     * --------------------------------------------------------------
     * OBTENER MOVIMIENTOS POR CUENTA
     * --------------------------------------------------------------
     * Consulta todos los movimientos asociados a una cuenta.
     */
    public List<MovimientoCuenta> obtenerMovimientosPorCuenta(int cuentaId) {
        List<MovimientoCuenta> lista = new ArrayList<>();

        String sql = "SELECT * FROM movimiento_cuenta WHERE cuenta_id = ? ORDER BY fecha DESC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, cuentaId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearMovimiento(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error obtenerMovimientosPorCuenta: " + e.getMessage());
        }

        return lista;
    }

    /**
     * --------------------------------------------------------------
     * 🔥 OBTENER TODOS LOS MOVIMIENTOS (para vistas administrativas)
     * --------------------------------------------------------------
     */
    public List<MovimientoCuenta> obtenerTodos() {
        List<MovimientoCuenta> lista = new ArrayList<>();

        String sql = "SELECT * FROM movimiento_cuenta ORDER BY fecha DESC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearMovimiento(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Error obtenerTodos: " + e.getMessage());
        }

        return lista;
    }
    /**
     * --------------------------------------------------------------
     * ELIMINAR UN MOVIMIENTO POR ID
     * --------------------------------------------------------------
     */
    public boolean eliminarMovimiento(int idMovimiento) {

        String sql = "DELETE FROM movimiento_cuenta WHERE id_movimiento = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMovimiento);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error eliminarMovimiento: " + e.getMessage());
            return false;
        }
    }
    /**
     * --------------------------------------------------------------
     * Registrar movimiento SIN especificar conexión.
     * Este método se usa fuera de ventas y crea su propia conexión.
     * --------------------------------------------------------------
     */
    public boolean registrarMovimiento(MovimientoCuenta mov) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return registrarMovimiento(mov, conn); // llama al método interno con conexión
        } catch (SQLException e) {
            System.err.println("❌ Error registrarMovimiento (sin conn): " + e.getMessage());
            return false;
        }
    }



    /**
     * --------------------------------------------------------------
     * MAPEO INTERNO DE RESULTSET → OBJETO MovimientoCuenta
     * --------------------------------------------------------------
     */
    private MovimientoCuenta mapearMovimiento(ResultSet rs) throws SQLException {

        MovimientoCuenta mov = new MovimientoCuenta();

        mov.setIdMovimiento(rs.getInt("id_movimiento"));
        mov.setCuentaId(rs.getInt("cuenta_id"));

        // Convierte string → enum de forma segura
        mov.setTipo(TipoMovimiento.fromString(rs.getString("tipo")));

        mov.setOrigen(rs.getString("origen"));
        mov.setMonto(rs.getBigDecimal("monto"));

        Timestamp ts = rs.getTimestamp("fecha");
        mov.setFecha(ts != null ? ts.toLocalDateTime() : LocalDateTime.now());

        mov.setObservacion(rs.getString("observacion"));

        return mov;
    }
}

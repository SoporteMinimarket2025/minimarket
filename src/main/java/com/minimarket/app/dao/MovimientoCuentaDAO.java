package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.MovimientoCuenta;
import com.minimarket.app.modelo.TipoMovimiento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovimientoCuentaDAO {

    // -----------------------------------
    // Métodos originales (con conexión propia)
    // -----------------------------------

    public boolean registrarMovimiento(MovimientoCuenta movimiento) {
        String sql = "INSERT INTO movimiento_cuenta (cuenta_id, tipo, monto, fecha, observacion) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, movimiento.getCuentaId());
            stmt.setString(2, movimiento.getTipo().toString());
            stmt.setBigDecimal(3, movimiento.getMonto());
            stmt.setTimestamp(4, Timestamp.valueOf(movimiento.getFecha()));
            stmt.setString(5, movimiento.getObservacion());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al registrar movimiento: " + e.getMessage());
            return false;
        }
    }

    public List<MovimientoCuenta> obtenerMovimientosPorCuenta(int cuentaId) {
        List<MovimientoCuenta> lista = new ArrayList<>();
        String sql = "SELECT * FROM movimiento_cuenta WHERE cuenta_id = ? ORDER BY fecha DESC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, cuentaId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                MovimientoCuenta mov = mapearMovimiento(rs);
                lista.add(mov);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener movimientos: " + e.getMessage());
        }

        return lista;
    }

    public List<MovimientoCuenta> obtenerTodos() {
        List<MovimientoCuenta> lista = new ArrayList<>();
        String sql = "SELECT * FROM movimiento_cuenta ORDER BY fecha DESC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                MovimientoCuenta mov = mapearMovimiento(rs);
                lista.add(mov);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener todos los movimientos: " + e.getMessage());
        }

        return lista;
    }

    public boolean eliminarMovimiento(int idMovimiento) {
        String sql = "DELETE FROM movimiento_cuenta WHERE id_movimiento = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMovimiento);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar movimiento: " + e.getMessage());
            return false;
        }
    }

    public MovimientoCuenta buscarPorId(int idMovimiento) {
        String sql = "SELECT * FROM movimiento_cuenta WHERE id_movimiento = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idMovimiento);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapearMovimiento(rs);
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar movimiento por ID: " + e.getMessage());
        }

        return null;
    }

    public List<MovimientoCuenta> filtrarPorTipo(TipoMovimiento tipo) {
        List<MovimientoCuenta> lista = new ArrayList<>();
        String sql = "SELECT * FROM movimiento_cuenta WHERE tipo = ? ORDER BY fecha DESC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tipo.toString());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                MovimientoCuenta mov = mapearMovimiento(rs);
                lista.add(mov);
            }

        } catch (SQLException e) {
            System.err.println("Error al filtrar movimientos por tipo: " + e.getMessage());
        }

        return lista;
    }

    public boolean actualizarMovimiento(MovimientoCuenta movimiento) {
        String sql = "UPDATE movimiento_cuenta SET cuenta_id = ?, tipo = ?, monto = ?, fecha = ?, observacion = ? WHERE id_movimiento = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, movimiento.getCuentaId());
            stmt.setString(2, movimiento.getTipo().toString());
            stmt.setBigDecimal(3, movimiento.getMonto());
            stmt.setTimestamp(4, Timestamp.valueOf(movimiento.getFecha()));
            stmt.setString(5, movimiento.getObservacion());
            stmt.setInt(6, movimiento.getIdMovimiento());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar movimiento: " + e.getMessage());
            return false;
        }
    }

    // -----------------------------------
    // Nuevos métodos con conexión externa (para transacciones)
    // -----------------------------------

    public boolean registrarMovimiento(MovimientoCuenta movimiento, Connection conn) throws SQLException {
        String sql = "INSERT INTO movimiento_cuenta (cuenta_id, tipo, monto, fecha, observacion) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, movimiento.getCuentaId());
            stmt.setString(2, movimiento.getTipo().toString());
            stmt.setBigDecimal(3, movimiento.getMonto());
            stmt.setTimestamp(4, Timestamp.valueOf(movimiento.getFecha()));
            stmt.setString(5, movimiento.getObservacion());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean actualizarMovimiento(MovimientoCuenta movimiento, Connection conn) throws SQLException {
        String sql = "UPDATE movimiento_cuenta SET cuenta_id = ?, tipo = ?, monto = ?, fecha = ?, observacion = ? WHERE id_movimiento = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, movimiento.getCuentaId());
            stmt.setString(2, movimiento.getTipo().toString());
            stmt.setBigDecimal(3, movimiento.getMonto());
            stmt.setTimestamp(4, Timestamp.valueOf(movimiento.getFecha()));
            stmt.setString(5, movimiento.getObservacion());
            stmt.setInt(6, movimiento.getIdMovimiento());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminarMovimiento(int idMovimiento, Connection conn) throws SQLException {
        String sql = "DELETE FROM movimiento_cuenta WHERE id_movimiento = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMovimiento);
            return stmt.executeUpdate() > 0;
        }
    }

    // -----------------------------------
    // Método auxiliar para mapear ResultSet
    // -----------------------------------
    private MovimientoCuenta mapearMovimiento(ResultSet rs) throws SQLException {
        MovimientoCuenta mov = new MovimientoCuenta();
        mov.setIdMovimiento(rs.getInt("id_movimiento"));
        mov.setCuentaId(rs.getInt("cuenta_id"));
        mov.setTipo(TipoMovimiento.fromString(rs.getString("tipo")));
        mov.setMonto(rs.getBigDecimal("monto"));
        mov.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
        mov.setObservacion(rs.getString("observacion"));
        return mov;
    }
}

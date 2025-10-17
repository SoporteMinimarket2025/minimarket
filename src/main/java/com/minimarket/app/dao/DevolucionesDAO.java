package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Devoluciones;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DevolucionesDAO {

    public List<Devoluciones> obtenerTodas() throws SQLException {
        List<Devoluciones> devoluciones = new ArrayList<>();
        String sql = "SELECT * FROM devoluciones";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                devoluciones.add(mapearDevolucion(rs));
            }
        }
        return devoluciones;
    }

    public Optional<Devoluciones> obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM devoluciones WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearDevolucion(rs));
                }
            }
        }
        return Optional.empty();
    }

    // 🔍 Buscar devoluciones por número de factura (venta_id)
    public List<Devoluciones> obtenerPorNumeroFactura(int ventaId) throws SQLException {
        List<Devoluciones> devoluciones = new ArrayList<>();
        String sql = "SELECT * FROM devoluciones WHERE venta_id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ventaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    devoluciones.add(mapearDevolucion(rs));
                }
            }
        }
        return devoluciones;
    }

    // 🔍 Buscar devoluciones por cédula del cliente
    public List<Devoluciones> obtenerPorCedulaCliente(String cedula) throws SQLException {
        List<Devoluciones> devoluciones = new ArrayList<>();
        String sql = """
                SELECT d.* 
                FROM devoluciones d
                JOIN ventas v ON d.venta_id = v.id_venta
                JOIN clientes c ON v.cliente_id = c.id
                WHERE c.cedula = ?
                """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cedula);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    devoluciones.add(mapearDevolucion(rs));
                }
            }
        }
        return devoluciones;
    }

    public boolean insertar(Devoluciones devolucion) throws SQLException {
        String sql = "INSERT INTO devoluciones (venta_id, producto_id, cantidad, motivo, fecha_devolucion, estado, monto_reembolso, comentarios) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            prepararStatement(stmt, devolucion);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Devoluciones devolucion) throws SQLException {
        String sql = "UPDATE devoluciones SET venta_id = ?, producto_id = ?, cantidad = ?, motivo = ?, fecha_devolucion = ?, estado = ?, monto_reembolso = ?, comentarios = ? WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            prepararStatement(stmt, devolucion);
            stmt.setInt(9, devolucion.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM devoluciones WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private Devoluciones mapearDevolucion(ResultSet rs) throws SQLException {
        return new Devoluciones(
                rs.getInt("id"),
                rs.getInt("venta_id"),
                rs.getInt("producto_id"),
                rs.getInt("cantidad"),
                rs.getString("motivo"),
                rs.getTimestamp("fecha_devolucion").toLocalDateTime(),
                rs.getString("estado"),
                rs.getBigDecimal("monto_reembolso"),
                rs.getString("comentarios")
        );
    }

    private void prepararStatement(PreparedStatement stmt, Devoluciones d) throws SQLException {
        stmt.setInt(1, d.getVentaId());
        stmt.setInt(2, d.getProductoId());
        stmt.setInt(3, d.getCantidad());
        stmt.setString(4, d.getMotivo());
        stmt.setTimestamp(5, Timestamp.valueOf(d.getFechaDevolucion()));
        stmt.setString(6, d.getEstado());
        stmt.setBigDecimal(7, d.getMontoReembolso());
        stmt.setString(8, d.getComentarios());
    }
}

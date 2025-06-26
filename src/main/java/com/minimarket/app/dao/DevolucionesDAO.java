package com.minimarket.app.dao;

import com.minimarket.app.modelo.Devoluciones;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Objects; // Importación añadida

public class DevolucionesDAO {
    private final Connection conn;

    public DevolucionesDAO(Connection conn) {
        this.conn = Objects.requireNonNull(conn, "La conexión no puede ser nula");
    }

    public List<Devoluciones> obtenerTodas() throws SQLException {
        List<Devoluciones> devoluciones = new ArrayList<>();
        String sql = "SELECT * FROM devoluciones";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                devoluciones.add(mapearDevolucion(rs));
            }
        }
        return devoluciones;
    }

    public Optional<Devoluciones> obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM devoluciones WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearDevolucion(rs));
                }
            }
        }
        return Optional.empty();
    }

    public boolean insertar(Devoluciones devolucion) throws SQLException {
        String sql = "INSERT INTO devoluciones (venta_id, producto_id, cantidad, " +
                "motivo, fecha_devolucion, estado, monto_reembolso, comentarios) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            prepararStatement(stmt, devolucion);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Devoluciones devolucion) throws SQLException {
        String sql = "UPDATE devoluciones SET venta_id = ?, producto_id = ?, " +
                "cantidad = ?, motivo = ?, fecha_devolucion = ?, estado = ?, " +
                "monto_reembolso = ?, comentarios = ? WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            prepararStatement(stmt, devolucion);
            stmt.setInt(9, devolucion.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM devoluciones WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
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

    private void prepararStatement(PreparedStatement stmt, Devoluciones devolucion)
            throws SQLException {
        stmt.setInt(1, devolucion.getVentaId());
        stmt.setInt(2, devolucion.getProductoId());
        stmt.setInt(3, devolucion.getCantidad());
        stmt.setString(4, devolucion.getMotivo());
        stmt.setTimestamp(5, Timestamp.valueOf(devolucion.getFechaDevolucion()));
        stmt.setString(6, devolucion.getEstado());
        stmt.setBigDecimal(7, devolucion.getMontoReembolso());
        stmt.setString(8, devolucion.getComentarios());
    }
}
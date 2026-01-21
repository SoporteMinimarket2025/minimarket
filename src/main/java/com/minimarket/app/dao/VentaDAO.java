package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.DetalleVenta;
import com.minimarket.app.modelo.FormaPago;
import com.minimarket.app.modelo.Venta;

import java.sql.*;
import java.util.List;

/**
 * DAO para la entidad Venta.
 * - insertarVenta(venta, conn) -> inserta usando conexión externa (recomendado)
 * - actualizarRutaTicket(idVenta, ruta, conn) -> actualiza ruta usando conexión externa
 * - obtenerVentaPorId(id) -> versión de solo lectura (usa conexión propia)
 */
public class VentaDAO {

    /**
     * Inserta la venta usando la conexión externa (no cierra la conexión).
     * Devuelve el id generado o -1 si falla.
     */
    public int insertarVenta(Venta venta, Connection conn) throws SQLException {
        String sql = """
            INSERT INTO venta (clienteId, usuarioId, fecha, total, formaPago, pagada, pago_recibido)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (venta.getClienteId() != null) stmt.setInt(1, venta.getClienteId());
            else stmt.setNull(1, Types.INTEGER);

            stmt.setInt(2, venta.getUsuarioId());
            stmt.setTimestamp(3, Timestamp.valueOf(venta.getFecha()));
            stmt.setBigDecimal(4, venta.getTotal());
            stmt.setString(5, venta.getFormaPago().name());
            stmt.setBoolean(6, venta.isPagada());
            stmt.setBigDecimal(7, venta.getPagoRecibido());

            int filas = stmt.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
            return -1;
        }
    }

    /**
     * Actualiza la ruta_ticket usando la conexión externa.
     * De esta forma evitamos abrir otra conexión dentro de la transacción.
     */
    public boolean actualizarRutaTicket(int idVenta, String ruta, Connection conn) {
        String sql = "UPDATE venta SET ruta_ticket = ? WHERE idVenta = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ruta);
            stmt.setInt(2, idVenta);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error en actualizarRutaTicket: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene una venta por su id (operación de solo lectura, usa su propia conexión).
     */
    public Venta obtenerVentaPorId(int idVenta) {
        String sql = "SELECT * FROM venta WHERE idVenta = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idVenta);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Venta venta = new Venta();
                    venta.setIdVenta(rs.getInt("idVenta"));
                    venta.setClienteId(rs.getInt("clienteId"));
                    venta.setUsuarioId(rs.getInt("usuarioId"));
                    venta.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
                    venta.setTotal(rs.getBigDecimal("total"));
                    venta.setFormaPago(FormaPago.valueOf(rs.getString("formaPago")));
                    venta.setPagada(rs.getBoolean("pagada"));
                    venta.setPagoRecibido(rs.getBigDecimal("pago_recibido"));
                    venta.setRutaTicket(rs.getString("ruta_ticket"));
                    return venta;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error obteniendo venta por ID: " + e.getMessage());
        }
        return null;
    }
}

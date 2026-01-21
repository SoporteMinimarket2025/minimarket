package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.DetalleVenta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para detalle_venta.
 * Provee dos versiones de insertar:
 *  - insertarDetalleVenta(detalle, conn) -> usar dentro de transacción
 *  - insertarDetalleVenta(detalle) -> abre su propia conexión (uso general)
 */
public class DetalleVentaDAO {

    /**
     * Insertar detalle usando conexión externa (recomendado dentro de ventas).
     */
    public boolean insertarDetalleVenta(DetalleVenta detalle, Connection conn) throws SQLException {
        String sql = "INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, detalle.getVentaId());
            stmt.setInt(2, detalle.getProductoId());
            stmt.setInt(3, detalle.getCantidad());
            stmt.setBigDecimal(4, detalle.getPrecioUnitario());
            stmt.setBigDecimal(5, detalle.getSubtotal());

            int filas = stmt.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) detalle.setIdDetalle(rs.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    /**
     * Inserta detalle usando conexión propia (uso independiente).
     */
    public boolean insertarDetalleVenta(DetalleVenta detalle) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return insertarDetalleVenta(detalle, conn);
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar detalle de venta: " + e.getMessage());
            return false;
        }
    }

    // Métodos de lectura/actualización/eliminación con conexión propia (puedes añadir versiones con conn si hace falta)
    public List<DetalleVenta> obtenerDetallesPorVenta(int ventaId) {
        List<DetalleVenta> lista = new ArrayList<>();
        String sql = "SELECT dv.*, p.nombre AS nombre_producto FROM detalle_venta dv JOIN producto p ON dv.producto_id = p.id WHERE dv.venta_id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ventaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    DetalleVenta detalle = mapearDetalle(rs);
                    detalle.setNombreProducto(rs.getString("nombre_producto"));
                    lista.add(detalle);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener detalles por venta: " + e.getMessage());
        }
        return lista;
    }

    // Otros métodos CRUD (puedes añadir versiones con Connection si las necesitas en transacciones)
    public boolean actualizarDetalleVenta(DetalleVenta detalle) {
        String sql = "UPDATE detalle_venta SET cantidad = ?, precio_unitario = ?, subtotal = ? WHERE id = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, detalle.getCantidad());
            stmt.setBigDecimal(2, detalle.getPrecioUnitario());
            stmt.setBigDecimal(3, detalle.getSubtotal());
            stmt.setInt(4, detalle.getIdDetalle());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar detalle de venta: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarDetalleVenta(int idDetalle) {
        String sql = "DELETE FROM detalle_venta WHERE id = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idDetalle);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar detalle de venta: " + e.getMessage());
            return false;
        }
    }

    private DetalleVenta mapearDetalle(ResultSet rs) throws SQLException {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setIdDetalle(rs.getInt("id"));
        detalle.setVentaId(rs.getInt("venta_id"));
        detalle.setProductoId(rs.getInt("producto_id"));
        detalle.setCantidad(rs.getInt("cantidad"));
        detalle.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
        detalle.setSubtotal(rs.getBigDecimal("subtotal"));
        return detalle;
    }
}

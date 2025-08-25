package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.DetalleVenta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para operaciones CRUD sobre detalle_venta.
 */
public class DetalleVentaDAO {

    /**
     * Inserta un nuevo detalle de venta usando conexión externa (para transacciones).
     */
    public boolean insertarDetalleVenta(DetalleVenta detalle, Connection conn) throws SQLException {
        String sql = "INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, detalle.getIdVenta());
            stmt.setInt(2, detalle.getIdProducto());
            stmt.setInt(3, detalle.getCantidad());
            stmt.setBigDecimal(4, detalle.getPrecioUnitario());
            stmt.setBigDecimal(5, detalle.getSubtotal());

            int filas = stmt.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        detalle.setIdDetalle(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    /**
     * Inserta detalle de venta con conexión propia (uso normal fuera de transacciones).
     */
    public boolean insertarDetalleVenta(DetalleVenta detalle) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return insertarDetalleVenta(detalle, conn);
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar detalle de venta: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene todos los detalles de venta.
     */
    public List<DetalleVenta> obtenerTodos() {
        List<DetalleVenta> lista = new ArrayList<>();
        String sql = "SELECT * FROM detalle_venta";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearDetalle(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener todos los detalles: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Obtiene detalles de venta por ID de venta.
     */
    public List<DetalleVenta> obtenerDetallesPorVenta(int ventaId) {
        List<DetalleVenta> lista = new ArrayList<>();
        String sql = "SELECT * FROM detalle_venta WHERE venta_id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ventaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearDetalle(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener detalles por venta: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Elimina un detalle de venta por su ID.
     */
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

    /**
     * Mapea un ResultSet a un objeto DetalleVenta.
     */
    private DetalleVenta mapearDetalle(ResultSet rs) throws SQLException {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setIdDetalle(rs.getInt("id"));
        detalle.setIdVenta(rs.getInt("venta_id"));
        detalle.setIdProducto(rs.getInt("producto_id"));
        detalle.setCantidad(rs.getInt("cantidad"));
        detalle.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
        detalle.setSubtotal(rs.getBigDecimal("subtotal"));
        return detalle;
    }
}

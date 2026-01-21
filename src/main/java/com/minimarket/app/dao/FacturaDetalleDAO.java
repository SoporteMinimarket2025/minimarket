package com.minimarket.app.dao;

import com.minimarket.app.modelo.FacturaDetalle;
import com.minimarket.app.modelo.Producto;
import com.minimarket.app.config.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FacturaDetalleDAO {

    /**
     * Obtiene los detalles (productos comprados) de una factura específica.
     * @param idFactura ID de la factura a consultar.
     * @return Lista de objetos FacturaDetalle con la información del producto, cantidad y subtotal.
     */
    public List<FacturaDetalle> obtenerDetallesPorFactura(int idFactura) {
        List<FacturaDetalle> listaDetalles = new ArrayList<>();

        String sql = "SELECT fd.id_detalle, fd.id_factura, fd.id_producto, p.nombre, " +
                "fd.cantidad, fd.precio_unitario, fd.subtotal " +
                "FROM factura_detalle fd " +
                "INNER JOIN producto p ON fd.id_producto = p.id " +
                "WHERE fd.id_factura = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idFactura);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                FacturaDetalle detalle = new FacturaDetalle();
                detalle.setIdDetalle(rs.getInt("id_detalle"));
                detalle.setIdFactura(rs.getInt("id_factura"));
                detalle.setIdProducto(rs.getInt("id_producto"));
                detalle.setCantidad(rs.getInt("cantidad"));
                detalle.setPrecioUnitario(rs.getDouble("precio_unitario"));
                detalle.setSubtotal(rs.getDouble("subtotal"));

                // Producto producto = new Producto();
                // producto.setId(rs.getInt("id_producto"));
                // producto.setNombre(rs.getString("nombre"));
                // Puedes agregar producto a FacturaDetalle si quieres

                listaDetalles.add(detalle);
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener los detalles de la factura: " + e.getMessage());
        }

        return listaDetalles;
    }

    /**
     * Inserta un nuevo detalle en una factura.
     */
    public boolean agregarDetalle(FacturaDetalle detalle) {
        String sql = "INSERT INTO factura_detalle (id_factura, id_producto, cantidad, precio_unitario, subtotal) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, detalle.getIdFactura());
            ps.setInt(2, detalle.getIdProducto());
            ps.setInt(3, detalle.getCantidad());
            ps.setDouble(4, detalle.getPrecioUnitario());
            ps.setDouble(5, detalle.getSubtotal());

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error al agregar detalle de factura: " + e.getMessage());
            return false;
        }
    }

    /**
     * Actualiza un detalle existente de una factura.
     */
    public boolean actualizarDetalle(FacturaDetalle detalle) {
        String sql = "UPDATE factura_detalle SET id_producto = ?, cantidad = ?, precio_unitario = ?, subtotal = ? " +
                "WHERE id_detalle = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, detalle.getIdProducto());
            ps.setInt(2, detalle.getCantidad());
            ps.setDouble(3, detalle.getPrecioUnitario());
            ps.setDouble(4, detalle.getSubtotal());
            ps.setInt(5, detalle.getIdDetalle());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar detalle de factura: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina un detalle de factura (por ejemplo, si se anula una devolución).
     */
    public boolean eliminarDetalle(int idDetalle) {
        String sql = "DELETE FROM factura_detalle WHERE id_detalle = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idDetalle);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar detalle: " + e.getMessage());
            return false;
        }
    }
}

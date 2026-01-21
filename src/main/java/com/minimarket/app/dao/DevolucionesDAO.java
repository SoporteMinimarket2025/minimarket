package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Devoluciones;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

/**
 * DAO DE DEVOLUCIONES
 * ---------------------------------------------
 * Maneja:
 *  - Listado de devoluciones
 *  - Registro VALIDADO de devoluciones
 *  - Reversión de inventario
 *  - Control contable (monto devuelto)
 */
public class DevolucionesDAO {

    // =====================================================
    // 1. LISTAR DEVOLUCIONES
    // =====================================================
    public ObservableList<Devoluciones> obtenerDevoluciones() {

        ObservableList<Devoluciones> lista = FXCollections.observableArrayList();

        String sql = """
            SELECT d.*, 
                   CONCAT(c.nombre,' ',c.apellido) cliente,
                   p.nombre producto,
                   CONCAT(u.nombre,' ',u.apellido) usuario
            FROM devoluciones d
            JOIN clientes c ON d.id_cliente = c.id
            JOIN productos p ON d.id_producto = p.id
            JOIN usuarios u ON d.id_usuario = u.id
            ORDER BY d.fecha_devolucion DESC
        """;

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Devoluciones d = new Devoluciones();
                d.setIdDevolucion(rs.getInt("id_devolucion"));
                d.setIdVenta(rs.getInt("id_venta"));
                d.setIdDetalle(rs.getInt("id_detalle"));
                d.setIdProducto(rs.getInt("id_producto"));
                d.setCantidad(rs.getInt("cantidad"));
                d.setMotivo(rs.getString("motivo"));
                d.setFechaDevolucion(rs.getDate("fecha_devolucion").toLocalDate());
                d.setIdCliente(rs.getInt("id_cliente"));
                d.setIdUsuario(rs.getInt("id_usuario"));
                d.setObservaciones(rs.getString("observaciones"));
                d.setIdFactura(rs.getInt("id_factura"));
                d.setMonto(rs.getDouble("monto"));

                d.setNombreCliente(rs.getString("cliente"));
                d.setNombreProducto(rs.getString("producto"));
                d.setNombreUsuario(rs.getString("usuario"));

                lista.add(d);
            }

        } catch (Exception e) {
            System.err.println("❌ Error obtenerDevoluciones: " + e.getMessage());
        }

        return lista;
    }

    // =====================================================
    // 2. REGISTRAR DEVOLUCIÓN (VALIDADA + INVENTARIO)
    // =====================================================
    public String registrarDevolucion(Devoluciones d) {

        Connection con = null;

        try {
            con = ConexionDB.obtenerConexion();
            con.setAutoCommit(false);

            // Cantidad vendida
            int vendida = obtenerCantidadVendida(con, d.getIdDetalle());

            // Cantidad ya devuelta
            int devuelta = obtenerCantidadDevolucionesPrevias(d.getIdDetalle());

            if (d.getCantidad() > (vendida - devuelta)) {
                con.rollback();
                return "Cantidad supera lo disponible para devolución.";
            }

            // Insertar devolución
            String sqlDev = """
                INSERT INTO devoluciones
                (id_venta, id_detalle, id_producto, cantidad, motivo,
                 fecha_devolucion, id_cliente, id_usuario,
                 observaciones, id_factura, monto)
                VALUES (?, ?, ?, ?, ?, CURRENT_DATE, ?, ?, ?, ?, ?)
            """;

            try (PreparedStatement ps = con.prepareStatement(sqlDev)) {

                ps.setInt(1, d.getIdVenta());
                ps.setInt(2, d.getIdDetalle());
                ps.setInt(3, d.getIdProducto());
                ps.setInt(4, d.getCantidad());
                ps.setString(5, d.getMotivo());
                ps.setInt(6, d.getIdCliente());
                ps.setInt(7, d.getIdUsuario());
                ps.setString(8, d.getObservaciones());

                if (d.getIdFactura() > 0)
                    ps.setInt(9, d.getIdFactura());
                else
                    ps.setNull(9, Types.INTEGER);

                ps.setDouble(10, d.getMonto());

                ps.executeUpdate();
            }

            // Revertir inventario
            String sqlInv = """
                UPDATE inventario
                SET cantidad = cantidad + ?
                WHERE producto_id = ?
            """;

            try (PreparedStatement ps = con.prepareStatement(sqlInv)) {
                ps.setInt(1, d.getCantidad());
                ps.setInt(2, d.getIdProducto());
                ps.executeUpdate();
            }

            con.commit();
            return null;

        } catch (Exception e) {
            try { if (con != null) con.rollback(); } catch (Exception ignored) {}
            return "Error registrar devolución: " + e.getMessage();
        } finally {
            try { if (con != null) con.setAutoCommit(true); } catch (Exception ignored) {}
        }
    }

    // =====================================================
    // 3. ELIMINAR DEVOLUCIÓN + REVERTIR INVENTARIO
    // =====================================================
    public String eliminarDevolucion(int idDevolucion) {

        Connection con = null;

        try {
            con = ConexionDB.obtenerConexion();
            con.setAutoCommit(false);

            int idProducto = 0, cantidad = 0;

            String sqlGet = "SELECT id_producto, cantidad FROM devoluciones WHERE id_devolucion = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlGet)) {
                ps.setInt(1, idDevolucion);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    idProducto = rs.getInt("id_producto");
                    cantidad = rs.getInt("cantidad");
                }
            }

            String sqlDel = "DELETE FROM devoluciones WHERE id_devolucion = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlDel)) {
                ps.setInt(1, idDevolucion);
                ps.executeUpdate();
            }

            String sqlInv = "UPDATE inventario SET cantidad = cantidad - ? WHERE producto_id = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlInv)) {
                ps.setInt(1, cantidad);
                ps.setInt(2, idProducto);
                ps.executeUpdate();
            }

            con.commit();
            return null;

        } catch (Exception e) {
            try { if (con != null) con.rollback(); } catch (Exception ignored) {}
            return "Error eliminar devolución: " + e.getMessage();
        }
    }

    // =====================================================
    // 4. AUXILIARES
    // =====================================================
    private int obtenerCantidadVendida(Connection con, int idDetalle) throws SQLException {
        String sql = "SELECT cantidad FROM detalle_venta WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDetalle);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }


    public int obtenerCantidadDevolucionesPrevias(int idDetalle) {
        String sql = "SELECT COALESCE(SUM(cantidad),0) FROM devoluciones WHERE id_detalle = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDetalle);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            return 0;
        }
    }
    public ObservableList<Devoluciones> buscarProductosVentaPorIdentificacion(String identificacion) {

        ObservableList<Devoluciones> lista = FXCollections.observableArrayList();

        String sql = """
        SELECT v.idVenta, dv.id AS id_detalle, dv.producto_id,
               dv.cantidad, v.clienteId, v.id_factura,
               CONCAT(c.nombre,' ',c.apellido) cliente,
               p.nombre producto
        FROM venta v
        JOIN clientes c ON v.clienteId = c.id
        JOIN detalle_venta dv ON v.idVenta = dv.venta_id
        JOIN productos p ON dv.producto_id = p.id
        WHERE c.identificacion = ?
          AND v.idVenta = (
              SELECT MAX(v2.idVenta)
              FROM venta v2
              WHERE v2.clienteId = c.id
          )
    """;

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identificacion);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Devoluciones d = new Devoluciones();
                d.setIdVenta(rs.getInt("idVenta"));
                d.setIdDetalle(rs.getInt("id_detalle"));
                d.setIdProducto(rs.getInt("producto_id"));
                d.setCantidad(rs.getInt("cantidad"));
                d.setIdCliente(rs.getInt("clienteId"));
                d.setIdFactura(rs.getInt("id_factura"));
                d.setNombreCliente(rs.getString("cliente"));
                d.setNombreProducto(rs.getString("producto"));
                lista.add(d);
            }

        } catch (Exception e) {
            System.err.println("Error buscarProductosVentaPorIdentificacion: " + e.getMessage());
        }

        return lista;
    }

}

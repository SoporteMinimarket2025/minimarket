package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Inventario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDate;

/**
 * DAO para la gestión de inventario.
 * Incluye CRUD, búsqueda, vencimientos y operaciones de stock.
 */
public class InventarioDAO {

    // =========================================================
    // 🔹 OBTENER TODO EL INVENTARIO
    // =========================================================
    public ObservableList<Inventario> obtenerInventario() {
        ObservableList<Inventario> lista = FXCollections.observableArrayList();

        String sql = """
            SELECT i.id, i.producto_id, p.codigo AS codigo_producto, p.nombre AS nombre_producto,
                   i.cantidad, i.fecha_vencimiento, i.fecha_entrada
            FROM inventario i
            JOIN productos p ON i.producto_id = p.id
            ORDER BY p.nombre ASC
        """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearInventario(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener inventario: " + e.getMessage());
        }

        return lista;
    }

    // =========================================================
    // 🔹 INSERTAR INVENTARIO
    // =========================================================
    public boolean insertarInventario(Inventario inventario) {
        String sql = """
            INSERT INTO inventario (producto_id, cantidad, fecha_vencimiento, fecha_entrada)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, inventario.getProductoId());
            stmt.setInt(2, inventario.getCantidad());

            // fecha vencimiento
            if (inventario.getFechaVencimiento() != null) {
                stmt.setDate(3, Date.valueOf(inventario.getFechaVencimiento()));
            } else {
                stmt.setNull(3, Types.DATE);
            }

            // fecha entrada
            if (inventario.getFechaEntrada() != null) {
                stmt.setDate(4, Date.valueOf(inventario.getFechaEntrada()));
            } else {
                stmt.setDate(4, Date.valueOf(LocalDate.now()));
            }

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar inventario: " + e.getMessage());
            return false;
        }
    }

    // =========================================================
    // 🔹 ACTUALIZAR INVENTARIO
    // =========================================================
    public boolean actualizarInventario(Inventario inventario) {
        String sql = """
            UPDATE inventario
            SET producto_id=?, cantidad=?, fecha_vencimiento=?, fecha_entrada=?
            WHERE id=?
        """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, inventario.getProductoId());
            stmt.setInt(2, inventario.getCantidad());

            if (inventario.getFechaVencimiento() != null) {
                stmt.setDate(3, Date.valueOf(inventario.getFechaVencimiento()));
            } else {
                stmt.setNull(3, Types.DATE);
            }

            if (inventario.getFechaEntrada() != null) {
                stmt.setDate(4, Date.valueOf(inventario.getFechaEntrada()));
            } else {
                stmt.setNull(4, Types.DATE);
            }

            stmt.setInt(5, inventario.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar inventario: " + e.getMessage());
            return false;
        }
    }

    // =========================================================
    // 🔹 ELIMINAR INVENTARIO
    // =========================================================
    public boolean eliminarInventario(int idInventario) {
        String sql = "DELETE FROM inventario WHERE id=?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idInventario);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar inventario: " + e.getMessage());
            return false;
        }
    }

    // =========================================================
    // 🔹 BUSCAR PRODUCTOS POR NOMBRE
    // =========================================================
    public ObservableList<Inventario> buscarPorNombre(String nombre) {
        ObservableList<Inventario> lista = FXCollections.observableArrayList();

        String sql = """
            SELECT i.id, i.producto_id, p.codigo AS codigo_producto, p.nombre AS nombre_producto,
                   i.cantidad, i.fecha_vencimiento, i.fecha_entrada
            FROM inventario i
            JOIN productos p ON i.producto_id = p.id
            WHERE p.nombre LIKE ?
        """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nombre + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                lista.add(mapearInventario(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al buscar inventario: " + e.getMessage());
        }

        return lista;
    }

    // =========================================================
    // 🔹 OBTENER CANTIDAD DISPONIBLE
    // =========================================================
    public int obtenerCantidadDisponible(int productoId) {
        String sql = "SELECT cantidad FROM inventario WHERE producto_id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productoId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("cantidad");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener cantidad disponible: " + e.getMessage());
        }

        return 0;
    }

    // =========================================================
    // 🔹 REDUCIR STOCK
    // =========================================================
    public boolean reducirStock(int productoId, int cantidad) {
        String sql = """
            UPDATE inventario SET cantidad = cantidad - ?
            WHERE producto_id = ? AND cantidad >= ?
        """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, cantidad);
            stmt.setInt(2, productoId);
            stmt.setInt(3, cantidad);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al reducir stock: " + e.getMessage());
            return false;
        }
    }

    // =========================================================
    // 🔹 REDUCIR STOCK (VERSIÓN PARA TRANSACCIONES)
    // =========================================================
    public boolean reducirStock(int productoId, int cantidad, Connection conn) throws SQLException {
        String sql = """
            UPDATE inventario SET cantidad = cantidad - ?
            WHERE producto_id = ? AND cantidad >= ?
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cantidad);
            stmt.setInt(2, productoId);
            stmt.setInt(3, cantidad);
            return stmt.executeUpdate() > 0;
        }
    }

    // =========================================================
    // 🔹 AUMENTAR STOCK (DEVOLUCIONES)
    // =========================================================
    public boolean aumentarStock(int productoId, int cantidad) {
        String sql = "UPDATE inventario SET cantidad = cantidad + ? WHERE producto_id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, cantidad);
            stmt.setInt(2, productoId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al aumentar stock: " + e.getMessage());
            return false;
        }
    }

    // =========================================================
    // 🔹 PRODUCTOS VENCIDOS O PRÓXIMOS A VENCER (7 DÍAS)
    // =========================================================
    public ObservableList<Inventario> obtenerVencidos() {
        ObservableList<Inventario> lista = FXCollections.observableArrayList();

        String sql = """
            SELECT i.id, i.producto_id, p.codigo AS codigo_producto, p.nombre AS nombre_producto,
                   i.cantidad, i.fecha_vencimiento, i.fecha_entrada
            FROM inventario i
            JOIN productos p ON i.producto_id = p.id
            WHERE i.fecha_vencimiento <= DATE_ADD(CURDATE(), INTERVAL 7 DAY)
        """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearInventario(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener productos vencidos: " + e.getMessage());
        }

        return lista;
    }

    // =========================================================
    // 🔹 MAPEO RESULTSET → OBJETO INVENTARIO
    // =========================================================
    private Inventario mapearInventario(ResultSet rs) throws SQLException {
        Inventario inv = new Inventario();

        inv.setId(rs.getInt("id"));
        inv.setProductoId(rs.getInt("producto_id"));
        inv.setCodigoProducto(rs.getString("codigo_producto"));
        inv.setNombreProducto(rs.getString("nombre_producto"));
        inv.setCantidad(rs.getInt("cantidad"));

        Date venc = rs.getDate("fecha_vencimiento");
        inv.setFechaVencimiento(venc != null ? venc.toLocalDate() : null);

        Date entrada = rs.getDate("fecha_entrada");
        inv.setFechaEntrada(entrada != null ? entrada.toLocalDate() : null);

        return inv;
    }
}

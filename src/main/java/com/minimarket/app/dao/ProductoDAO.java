package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Categoria;
import com.minimarket.app.modelo.Producto;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class ProductoDAO {

    public List<Producto> obtenerTodos() {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT * FROM productos";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener productos: " + e.getMessage());
        }
        return productos;
    }

    public Producto obtenerPorId(int id) {
        String sql = "SELECT * FROM productos WHERE id = ?";
        Producto producto = null;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    producto = mapearProducto(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener producto por ID: " + e.getMessage());
        }
        return producto;
    }

    public boolean agregarProducto(Producto producto) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return agregarProducto(producto, conn);
        }
    }

    // ✅ Versión para transacciones
    public boolean agregarProducto(Producto producto, Connection conn) throws SQLException {
        String sql = "INSERT INTO productos (nombre, precio, stock, categoria_id, fecha_vencimiento, fecha_entrada) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, producto.getNombre());
            stmt.setBigDecimal(2, producto.getPrecio()); // ✅ BigDecimal
            stmt.setInt(3, producto.getStock());
            stmt.setInt(4, producto.getCategoria().getId());
            stmt.setDate(5, producto.getFechaVencimiento() != null ? Date.valueOf(producto.getFechaVencimiento()) : null);
            stmt.setDate(6, producto.getFechaEntrada() != null ? Date.valueOf(producto.getFechaEntrada()) : Date.valueOf(LocalDate.now()));

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean actualizarProducto(Producto producto) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return actualizarProducto(producto, conn);
        }
    }

    // ✅ Versión para transacciones
    public boolean actualizarProducto(Producto producto, Connection conn) throws SQLException {
        String sql = "UPDATE productos SET nombre = ?, precio = ?, stock = ?, categoria_id = ?, fecha_vencimiento = ?, fecha_entrada = ? WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, producto.getNombre());
            stmt.setBigDecimal(2, producto.getPrecio()); // ✅ BigDecimal
            stmt.setInt(3, producto.getStock());
            stmt.setInt(4, producto.getCategoria().getId());
            stmt.setDate(5, producto.getFechaVencimiento() != null ? Date.valueOf(producto.getFechaVencimiento()) : null);
            stmt.setDate(6, producto.getFechaEntrada() != null ? Date.valueOf(producto.getFechaEntrada()) : Date.valueOf(LocalDate.now()));
            stmt.setInt(7, producto.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminarProducto(int id) throws SQLException {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return eliminarProducto(id, conn);
        }
    }

    // ✅ Versión para transacciones
    public boolean eliminarProducto(int id, Connection conn) throws SQLException {
        String sql = "DELETE FROM productos WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Producto> buscarPorNombre(String nombre) {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE nombre LIKE ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nombre + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapearProducto(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar productos por nombre: " + e.getMessage());
        }
        return productos;
    }

    public boolean descontarStock(int idProducto, int cantidad) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return descontarStock(idProducto, cantidad, conn);
        } catch (SQLException e) {
            System.err.println("Error al descontar stock: " + e.getMessage());
            return false;
        }
    }

    // ✅ Versión para transacciones
    public boolean descontarStock(int idProducto, int cantidad, Connection conn) throws SQLException {
        String sql = "UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cantidad);
            stmt.setInt(2, idProducto);
            stmt.setInt(3, cantidad);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean sumarStock(int idProducto, int cantidad) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return sumarStock(idProducto, cantidad, conn);
        } catch (SQLException e) {
            System.err.println("Error al sumar stock: " + e.getMessage());
            return false;
        }
    }

    // ✅ Versión para transacciones
    public boolean sumarStock(int idProducto, int cantidad, Connection conn) throws SQLException {
        String sql = "UPDATE productos SET stock = stock + ? WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cantidad);
            stmt.setInt(2, idProducto);
            return stmt.executeUpdate() > 0;
        }
    }

    // 🔹 Método para mapear producto
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getBigDecimal("precio"), // ✅ BigDecimal
                rs.getInt("stock"),
                new Categoria(rs.getInt("categoria_id"), ""),
                rs.getDate("fecha_vencimiento") != null ? rs.getDate("fecha_vencimiento").toLocalDate() : null,
                rs.getDate("fecha_entrada") != null ? rs.getDate("fecha_entrada").toLocalDate() : null
        );
    }
}

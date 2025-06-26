package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Inventario;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class InventarioDAO {

    // Métodos mejorados con manejo de transacciones
    public List<Inventario> obtenerTodosLosProductos() {
        List<Inventario> inventarioList = new ArrayList<>();
        String sql = "SELECT * FROM inventario ORDER BY nombre";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                inventarioList.add(mapearProducto(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener productos: " + e.getMessage());
        }
        return inventarioList;
    }

    public Inventario obtenerProductoPorId(int idProducto) {
        String sql = "SELECT * FROM inventario WHERE idProducto = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idProducto);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener producto ID " + idProducto + ": " + e.getMessage());
        }
        return null;
    }

    public boolean insertarProducto(Inventario producto) {
        String sql = "INSERT INTO inventario (nombre, descripcion, cantidad, precio, proveedor, fechaIngreso, fechaVencimiento) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionDB.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, producto.getNombre());
                stmt.setString(2, producto.getDescripcion());
                stmt.setInt(3, producto.getCantidad());
                stmt.setBigDecimal(4, producto.getPrecio());
                stmt.setString(5, producto.getProveedor());
                stmt.setTimestamp(6, Timestamp.valueOf(producto.getFechaIngreso()));

                if (producto.getFechaVencimiento() != null) {
                    stmt.setDate(7, Date.valueOf(producto.getFechaVencimiento()));
                } else {
                    stmt.setNull(7, Types.DATE);
                }

                int affectedRows = stmt.executeUpdate();

                if (affectedRows > 0) {
                    try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            producto.setIdProducto(generatedKeys.getInt(1));
                        }
                    }
                    conn.commit();
                    return true;
                }
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error al hacer rollback: " + ex.getMessage());
                }
            }
            System.err.println("Error al insertar producto: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar conexión: " + e.getMessage());
                }
            }
        }
        return false;
    }

    public boolean actualizarProducto(Inventario producto) {
        String sql = "UPDATE inventario SET nombre = ?, descripcion = ?, cantidad = ?, " +
                "precio = ?, proveedor = ?, fechaVencimiento = ? WHERE idProducto = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, producto.getNombre());
            stmt.setString(2, producto.getDescripcion());
            stmt.setInt(3, producto.getCantidad());
            stmt.setBigDecimal(4, producto.getPrecio());
            stmt.setString(5, producto.getProveedor());

            if (producto.getFechaVencimiento() != null) {
                stmt.setDate(6, Date.valueOf(producto.getFechaVencimiento()));
            } else {
                stmt.setNull(6, Types.DATE);
            }

            stmt.setInt(7, producto.getIdProducto());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar producto ID " + producto.getIdProducto() + ": " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarProducto(int idProducto) {
        String sql = "DELETE FROM inventario WHERE idProducto = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idProducto);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar producto ID " + idProducto + ": " + e.getMessage());
            return false;
        }
    }

    public List<Inventario> obtenerProductosProximosAVencer(int dias) {
        List<Inventario> productos = new ArrayList<>();
        String sql = "SELECT * FROM inventario WHERE fechaVencimiento BETWEEN ? AND ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            LocalDate hoy = LocalDate.now();
            stmt.setDate(1, Date.valueOf(hoy));
            stmt.setDate(2, Date.valueOf(hoy.plusDays(dias)));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapearProducto(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener productos próximos a vencer: " + e.getMessage());
        }
        return productos;
    }

    private Inventario mapearProducto(ResultSet rs) throws SQLException {
        return new Inventario(
                rs.getInt("idProducto"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getInt("cantidad"),
                rs.getBigDecimal("precio"),
                rs.getString("proveedor"),
                rs.getTimestamp("fechaIngreso").toLocalDateTime(),
                rs.getDate("fechaVencimiento") != null ? rs.getDate("fechaVencimiento").toLocalDate() : null
        );
    }
}
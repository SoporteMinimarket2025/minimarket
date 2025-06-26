package com.minimarket.app.dao;

import com.minimarket.app.modelo.Producto;
import com.minimarket.app.modelo.Categoria;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    private final Connection connection;

    public ProductoDAO(Connection connection) {
        this.connection = connection;
    }

    // Consultas actualizadas con fecha_vencimiento
    public List<Producto> obtenerTodos() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT p.id, p.nombre, p.precio, p.stock, p.codigoBarras, p.fecha_vencimiento, " +
                "c.id AS categoria_id, c.nombre AS categoria_nombre FROM productos p " +
                "LEFT JOIN categorias c ON p.categoria_id = c.id";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        return productos;
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Date fechaVencimientoBD = rs.getDate("fecha_vencimiento");
        LocalDate fechaVencimiento = (fechaVencimientoBD != null) ?
                fechaVencimientoBD.toLocalDate() : null;

        return new Producto(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getDouble("precio"),
                rs.getInt("stock"),
                rs.getString("codigoBarras"),
                new Categoria(rs.getInt("categoria_id"), rs.getString("categoria_nombre")),
                fechaVencimiento
        );
    }

    public boolean agregarProducto(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos (nombre, precio, stock, codigoBarras, categoria_id, fecha_vencimiento) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, producto.getNombre());
            stmt.setDouble(2, producto.getPrecio());
            stmt.setInt(3, producto.getStock());
            stmt.setString(4, producto.getCodigoBarras());
            stmt.setInt(5, producto.getCategoria().getId());
            stmt.setDate(6, producto.getFechaVencimiento() != null ?
                    Date.valueOf(producto.getFechaVencimiento()) : null);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0 && stmt.getGeneratedKeys().next()) {
                producto.setId(stmt.getGeneratedKeys().getInt(1));
            }
            return affectedRows > 0;
        }
    }

    // ... (otros métodos actualizados de manera similar) ...
}
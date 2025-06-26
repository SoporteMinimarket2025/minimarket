package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Venta;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    public int insertarVenta(Venta venta) {
        String sql = "INSERT INTO venta (fecha, total) VALUES (?, ?)";
        int idGenerado = -1;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));
            stmt.setBigDecimal(2, venta.getTotal());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getInt(1);
                        venta.setIdVenta(idGenerado); // Actualizamos el ID en el objeto
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar venta: " + e.getMessage());
        }
        return idGenerado;
    }

    public Venta obtenerVentaPorId(int idVenta) {
        String sql = "SELECT * FROM venta WHERE idVenta = ?";
        Venta venta = null;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idVenta);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    venta = new Venta();
                    venta.setIdVenta(rs.getInt("idVenta"));
                    venta.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
                    venta.setTotal(rs.getBigDecimal("total"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener venta: " + e.getMessage());
        }
        return venta;
    }

    // Resto de métodos permanecen similares pero usando setters donde sea necesario
}
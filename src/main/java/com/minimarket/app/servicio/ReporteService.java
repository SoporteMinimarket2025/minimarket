package com.minimarket.app.servicio;

import com.minimarket.app.config.ConexionDB;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReporteService {

    public int obtenerTotalVentasPorFecha(LocalDate fecha) {
        String sql = "SELECT COUNT(*) FROM factura WHERE DATE(fecha) = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(fecha));
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double obtenerTotalFacturadoPorFecha(LocalDate fecha) {
        String sql = "SELECT SUM(total) FROM factura WHERE DATE(fecha) = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(fecha));
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getDouble(1);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public List<String> obtenerProductosMasVendidos() {
        String sql = """
            SELECT p.nombre, SUM(d.cantidad) AS total
            FROM detalle_venta d
            JOIN producto p ON d.idProducto = p.idProducto
            GROUP BY p.nombre
            ORDER BY total DESC
            LIMIT 5
        """;
        List<String> resultados = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String nombre = rs.getString("nombre");
                int cantidad = rs.getInt("total");
                resultados.add(nombre + " (" + cantidad + ")");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultados;
    }
}


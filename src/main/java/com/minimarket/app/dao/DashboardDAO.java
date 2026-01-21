package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO del Dashboard
 * Obtiene métricas reales desde MySQL
 */
public class DashboardDAO {

    // ======================= MODELO INTERNO =======================
    public static class ProductoDashboard {
        private String nombre;
        private int cantidad;
        private double total;

        public ProductoDashboard(String nombre, int cantidad, double total) {
            this.nombre = nombre;
            this.cantidad = cantidad;
            this.total = total;
        }

        public String getNombre() { return nombre; }
        public int getCantidad() { return cantidad; }
        public double getTotal() { return total; }
    }

    // ======================= MÉTRICAS =======================

    /**
     * Total de ventas del día
     */
    public double totalVentasHoy() {
        String sql = "SELECT IFNULL(SUM(total),0) FROM factura WHERE tipo='VENTA' AND fecha = CURDATE()";
        return ejecutarDouble(sql);
    }

    /**
     * Total de devoluciones del día
     */
    public double totalDevolucionesHoy() {
        // Corregido aquí: fecha_devolucion en lugar de fecha
        String sql = "SELECT IFNULL(SUM(monto),0) FROM devoluciones WHERE fecha_devolucion = CURDATE()";
        return ejecutarDouble(sql);
    }

    /**
     * Ventas netas del día (ventas - devoluciones)
     */
    public double ventasNetasHoy() {
        return totalVentasHoy() - totalDevolucionesHoy();
    }

    /**
     * Cantidad de ventas del día
     */
    public int cantidadVentasHoy() {
        String sql = "SELECT COUNT(*) FROM factura WHERE tipo='VENTA' AND fecha = CURDATE()";
        try (Connection cn = ConexionDB.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Clientes activos
     */
    public int clientesActivos() {
        String sql = "SELECT COUNT(*) FROM clientes WHERE activo = 1";
        try (Connection cn = ConexionDB.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // ======================= TABLA =======================

    /**
     * Productos más vendidos
     */
    public List<ProductoDashboard> productosMasVendidos() {

        List<ProductoDashboard> lista = new ArrayList<>();

        String sql = """
            SELECT p.nombre,
                   SUM(fd.cantidad) AS cantidad,
                   SUM(fd.subtotal) AS total
            FROM factura_detalle fd
            JOIN productos p ON p.id = fd.id_producto
            JOIN factura f ON f.id_factura = fd.id_factura
            WHERE f.tipo = 'VENTA'
            GROUP BY p.nombre
            ORDER BY cantidad DESC
            LIMIT 10
        """;

        try (Connection cn = ConexionDB.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new ProductoDashboard(
                        rs.getString("nombre"),
                        rs.getInt("cantidad"),
                        rs.getDouble("total")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    // ======================= UTIL =======================

    /**
     * Ejecuta una consulta que retorna un double
     */
    private double ejecutarDouble(String sql) {
        try (Connection cn = ConexionDB.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getDouble(1) : 0;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}

package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import java.sql.*;

/**
 * DAO para cierre de caja diario
 */
public class CierreCajaDAO {

    // 🔹 Total ventas del día
    public double totalVentasHoy() {
        String sql = """
            SELECT IFNULL(SUM(total),0)
            FROM factura
            WHERE tipo = 'VENTA'
            AND fecha = CURDATE()
        """;

        try (Connection cn = ConexionDB.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getDouble(1) : 0;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // 🔹 Total devoluciones del día
    public double totalDevolucionesHoy() {
        String sql = """
            SELECT IFNULL(SUM(monto),0)
            FROM devoluciones
            WHERE DATE(fecha_devolucion) = CURDATE()
        """;

        try (Connection cn = ConexionDB.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getDouble(1) : 0;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // 🔹 Cantidad de ventas
    public int cantidadVentasHoy() {
        String sql = """
            SELECT COUNT(*)
            FROM factura
            WHERE tipo = 'VENTA'
            AND fecha = CURDATE()
        """;

        try (Connection cn = ConexionDB.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}

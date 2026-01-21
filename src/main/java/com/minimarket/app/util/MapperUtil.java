package com.minimarket.app.util;

import com.minimarket.app.modelo.Inventario;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MapperUtil {

    /**
     * 🧾 Convierte una fila del ResultSet en un objeto Inventario.
     * Compatible con la clase Inventario actual del modelo.
     */
    public static Inventario mapInventario(ResultSet rs) throws SQLException {
        Inventario inv = new Inventario();

        // ID del registro del inventario
        inv.setId(rs.getInt("id"));

        // ID del producto relacionado
        inv.setProductoId(rs.getInt("producto_id"));

        // Nombre del producto (si la consulta lo incluye)
        inv.setNombreProducto(rs.getString("nombre_producto"));

        // Cantidad disponible en el inventario
        inv.setCantidad(rs.getInt("cantidad"));

        // Fecha de vencimiento (puede ser null)
        if (rs.getDate("fecha_vencimiento") != null) {
            inv.setFechaVencimiento(rs.getDate("fecha_vencimiento").toLocalDate());
        }

        // Fecha de entrada al inventario (puede ser null)
        if (rs.getDate("fecha_entrada") != null) {
            inv.setFechaEntrada(rs.getDate("fecha_entrada").toLocalDate());
        }

        return inv;
    }

    // 🧩 Aquí puedes agregar más métodos de mapeo si lo necesitas
}

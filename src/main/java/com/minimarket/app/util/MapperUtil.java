package com.minimarket.app.util;

import com.minimarket.app.modelo.Inventario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class MapperUtil {

    // 🧾 Mapear un producto del inventario
    public static Inventario mapInventario(ResultSet rs) throws SQLException {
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

    // 🧩 Aquí puedes agregar más métodos, por ejemplo:
    // public static Usuario mapUsuario(ResultSet rs) { ... }
    // public static Factura mapFactura(ResultSet rs) { ... }

}


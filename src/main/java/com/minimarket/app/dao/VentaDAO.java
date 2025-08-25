package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.FormaPago;
import com.minimarket.app.modelo.Venta;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    // Inserta venta usando conexión externa (para transacción)
    public int insertarVenta(Venta venta, Connection conn) throws SQLException {
        String sql = "INSERT INTO venta (clienteId, usuarioId, fecha, total, formaPago) VALUES (?, ?, ?, ?, ?)";
        int idGenerado = -1;

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Cliente puede ser null
            if (venta.getClienteId() != null && venta.getClienteId() > 0) {
                stmt.setInt(1, venta.getClienteId());
            } else {
                stmt.setNull(1, Types.INTEGER);
            }

            stmt.setInt(2, venta.getUsuarioId());
            stmt.setTimestamp(3, Timestamp.valueOf(venta.getFecha()));
            stmt.setBigDecimal(4, venta.getTotal());
            stmt.setString(5, venta.getFormaPago().name());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getInt(1);
                        venta.setIdVenta(idGenerado);
                    }
                }
            }
        }
        return idGenerado;
    }

    // Método sin transacción (para consultas normales)
    public int insertarVenta(Venta venta) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            return insertarVenta(venta, conn);
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar venta: " + e.getMessage());
            return -1;
        }
    }

    // Obtener venta por ID
    public Venta obtenerVentaPorId(int idVenta) {
        Venta venta = null;
        String sql = "SELECT * FROM venta WHERE idVenta = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idVenta);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                venta = new Venta();
                venta.setIdVenta(rs.getInt("idVenta"));

                int clienteId = rs.getInt("clienteId");
                venta.setClienteId(rs.wasNull() ? null : clienteId);

                venta.setUsuarioId(rs.getInt("usuarioId"));
                venta.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
                venta.setTotal(rs.getBigDecimal("total"));
                venta.setFormaPago(FormaPago.valueOf(rs.getString("formaPago")));

                venta.setDetalles(new DetalleVentaDAO().obtenerDetallesPorVenta(idVenta));
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener venta por ID: " + e.getMessage());
        }

        return venta;
    }

    public List<Venta> obtenerTodas() {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT * FROM venta ORDER BY fecha DESC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Venta venta = new Venta();
                venta.setIdVenta(rs.getInt("idVenta"));

                int clienteId = rs.getInt("clienteId");
                venta.setClienteId(rs.wasNull() ? null : clienteId);

                venta.setUsuarioId(rs.getInt("usuarioId"));
                venta.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
                venta.setTotal(rs.getBigDecimal("total"));
                venta.setFormaPago(FormaPago.valueOf(rs.getString("formaPago")));

                venta.setDetalles(new DetalleVentaDAO().obtenerDetallesPorVenta(venta.getIdVenta()));

                lista.add(venta);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener todas las ventas: " + e.getMessage());
        }

        return lista;
    }

    // Método para obtener conexión externa
    public Connection getConnection() throws SQLException {
        return ConexionDB.obtenerConexion();
    }
}

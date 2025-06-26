package com.minimarket.app.dao;

import com.minimarket.app.modelo.Factura;
import com.minimarket.app.modelo.Cuenta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FacturaDAO {
    private Connection connection;

    public FacturaDAO(Connection connection) {
        this.connection = connection;
    }

    // Crear una nueva factura
    public boolean crearFactura(Factura factura) throws SQLException {
        String sql = "INSERT INTO facturas (fecha, total, tipo, id_cliente) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setDate(1, new java.sql.Date(factura.getFecha().getTime()));
            stmt.setDouble(2, factura.getTotal());
            stmt.setString(3, factura.getTipo());
            stmt.setInt(4, factura.getIdCliente());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        factura.setIdFactura(rs.getInt(1));
                        return true;
                    }
                }
            }
            return false;
        }
    }

    // Obtener factura por ID
    public Factura obtenerFactura(int idFactura) throws SQLException {
        String sql = "SELECT * FROM facturas WHERE id_factura = ?";
        Factura factura = null;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idFactura);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    factura = new Factura();
                    factura.setIdFactura(rs.getInt("id_factura"));
                    factura.setFecha(rs.getDate("fecha"));
                    factura.setTotal(rs.getDouble("total"));
                    factura.setTipo(rs.getString("tipo"));
                    factura.setIdCliente(rs.getInt("id_cliente"));
                }
            }
        }
        return factura;
    }

    // Actualizar una factura
    public boolean actualizarFactura(Factura factura) throws SQLException {
        String sql = "UPDATE facturas SET fecha = ?, total = ?, tipo = ?, id_cliente = ? WHERE id_factura = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, new java.sql.Date(factura.getFecha().getTime()));
            stmt.setDouble(2, factura.getTotal());
            stmt.setString(3, factura.getTipo());
            stmt.setInt(4, factura.getIdCliente());
            stmt.setInt(5, factura.getIdFactura());

            return stmt.executeUpdate() > 0;
        }
    }

    // Eliminar una factura
    public boolean eliminarFactura(int idFactura) throws SQLException {
        String sql = "DELETE FROM facturas WHERE id_factura = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idFactura);
            return stmt.executeUpdate() > 0;
        }
    }

    // Obtener todas las facturas de un cliente
    public List<Factura> obtenerFacturasPorCliente(int idCliente) throws SQLException {
        List<Factura> facturas = new ArrayList<>();
        String sql = "SELECT * FROM facturas WHERE id_cliente = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Factura factura = new Factura();
                    factura.setIdFactura(rs.getInt("id_factura"));
                    factura.setFecha(rs.getDate("fecha"));
                    factura.setTotal(rs.getDouble("total"));
                    factura.setTipo(rs.getString("tipo"));
                    factura.setIdCliente(rs.getInt("id_cliente"));

                    facturas.add(factura);
                }
            }
        }
        return facturas;
    }

    // Método para asociar una cuenta a una factura (si aplica)
    public boolean asociarCuentaAFactura(int idFactura, int idCuenta) throws SQLException {
        String sql = "UPDATE facturas SET id_cuenta = ? WHERE id_factura = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCuenta);
            stmt.setInt(2, idFactura);
            return stmt.executeUpdate() > 0;
        }
    }
}
package com.minimarket.app.dao;

import com.minimarket.app.modelo.FacturaElectronica;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FacturaElectronicaDAO {
    private final Connection connection;

    public FacturaElectronicaDAO(Connection connection) {
        this.connection = connection;
    }

    // Obtener todas las facturas
    public List<FacturaElectronica> obtenerTodas() throws SQLException {
        List<FacturaElectronica> facturas = new ArrayList<>();
        String sql = "SELECT * FROM facturas_electronicas";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                facturas.add(new FacturaElectronica(
                        rs.getInt("idFacturaElectronica"),
                        rs.getInt("idFactura"),
                        rs.getString("codigoAutorizacion")
                ));
            }
        }
        return facturas;
    }

    // Buscar por ID
    public FacturaElectronica obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM facturas_electronicas WHERE idFacturaElectronica = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new FacturaElectronica(
                            rs.getInt("idFacturaElectronica"),
                            rs.getInt("idFactura"),
                            rs.getString("codigoAutorizacion")
                    );
                }
            }
        }
        return null; // Si no se encuentra
    }

    // Insertar nueva factura
    public boolean agregar(FacturaElectronica factura) throws SQLException {
        String sql = "INSERT INTO facturas_electronicas (idFactura, codigoAutorizacion) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, factura.getIdFactura());
            stmt.setString(2, factura.getCodigoAutorizacion());
            return stmt.executeUpdate() > 0;
        }
    }

    // Actualizar factura existente
    public boolean actualizar(FacturaElectronica factura) throws SQLException {
        String sql = "UPDATE facturas_electronicas SET idFactura=?, codigoAutorizacion=? WHERE idFacturaElectronica=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, factura.getIdFactura());
            stmt.setString(2, factura.getCodigoAutorizacion());
            stmt.setInt(3, factura.getIdFacturaElectronica());
            return stmt.executeUpdate() > 0;
        }
    }

    // Eliminar factura
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM facturas_electronicas WHERE idFacturaElectronica=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
}

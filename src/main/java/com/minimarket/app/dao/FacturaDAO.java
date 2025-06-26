package com.minimarket.app.dao;

import com.minimarket.app.modelo.Factura;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FacturaDAO {
    private Connection connection;

    // Constructor que recibe la conexión a la base de datos
    public FacturaDAO(Connection connection) {
        this.connection = connection;
    }

    // Método para obtener todas las facturas
    public List<Factura> obtenerTodas() {
        List<Factura> facturas = new ArrayList<>();
        String sql = "SELECT * FROM facturas";  // Asegúrate de que este sea el nombre correcto de la tabla

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int idFactura = rs.getInt("idFactura");
                Date fecha = rs.getDate("fecha");
                double total = rs.getDouble("total");

                Factura factura = new Factura(idFactura, fecha, total);
                facturas.add(factura);
            }
        } catch (SQLException e) {
            e.printStackTrace();  // Manejo de errores, puede ser más avanzado según sea necesario
        }
        return facturas;
    }

    // Método para obtener una factura por su ID
    public Factura obtenerPorId(int idFactura) {
        Factura factura = null;
        String sql = "SELECT * FROM facturas WHERE idFactura = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idFactura);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Date fecha = rs.getDate("fecha");
                    double total = rs.getDouble("total");
                    factura = new Factura(idFactura, fecha, total);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();  // Manejo de errores
        }
        return factura;
    }

    // Método para agregar una nueva factura
    public boolean agregarFactura(Factura factura) {
        String sql = "INSERT INTO facturas (fecha, total) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, new java.sql.Date(factura.getFecha().getTime())); // Convertir a java.sql.Date
            stmt.setDouble(2, factura.getTotal());
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0; // Si filasAfectadas es mayor que 0, la inserción fue exitosa
        } catch (SQLException e) {
            e.printStackTrace();  // Manejo de errores
        }
        return false;
    }

    // Método para actualizar una factura
    public boolean actualizarFactura(Factura factura) {
        String sql = "UPDATE facturas SET fecha = ?, total = ? WHERE idFactura = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, new java.sql.Date(factura.getFecha().getTime())); // Convertir a java.sql.Date
            stmt.setDouble(2, factura.getTotal());
            stmt.setInt(3, factura.getIdFactura());
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0; // Si filasAfectadas es mayor que 0, la actualización fue exitosa
        } catch (SQLException e) {
            e.printStackTrace();  // Manejo de errores
        }
        return false;
    }

    // Método para eliminar una factura
    public boolean eliminarFactura(int idFactura) {
        String sql = "DELETE FROM facturas WHERE idFactura = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idFactura);
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0; // Si filasAfectadas es mayor que 0, la eliminación fue exitosa
        } catch (SQLException e) {
            e.printStackTrace();  // Manejo de errores
        }
        return false;
    }
}

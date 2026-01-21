package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Proveedor;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO {

    // Método para mapear ResultSet a Proveedor
    private Proveedor mapearProveedor(ResultSet rs) throws SQLException {
        Proveedor p = new Proveedor();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setTelefono(rs.getString("telefono"));
        p.setCorreo(rs.getString("correo"));
        p.setDireccion(rs.getString("direccion"));
        p.setRunt(rs.getString("runt"));

        // Manejo seguro de fechaRegistro para evitar NullPointerException
        Date fecha = rs.getDate("fecha_registro");
        if (fecha != null) {
            p.setFechaRegistro(fecha.toLocalDate());
        } else {
            p.setFechaRegistro(null);
        }

        p.setActivo(rs.getBoolean("activo"));
        return p;
    }

    // Obtener todos los proveedores
    public List<Proveedor> obtenerTodos() {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT * FROM proveedores ORDER BY nombre";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                proveedores.add(mapearProveedor(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener proveedores: " + e.getMessage());
            e.printStackTrace();
        }
        return proveedores;
    }

    // Obtener proveedor por ID
    public Proveedor obtenerPorId(int id) {
        String sql = "SELECT * FROM proveedores WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearProveedor(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener proveedor ID " + id + ": " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Insertar nuevo proveedor
    public boolean insertar(Proveedor proveedor) {
        String sql = "INSERT INTO proveedores (nombre, telefono, correo, direccion, runt, fecha_registro, activo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, proveedor.getNombre());
            stmt.setString(2, proveedor.getTelefono());
            stmt.setString(3, proveedor.getCorreo());
            stmt.setString(4, proveedor.getDireccion());
            stmt.setString(5, proveedor.getRunt());

            // Verificar si fechaRegistro es null para evitar errores
            if (proveedor.getFechaRegistro() != null) {
                stmt.setDate(6, Date.valueOf(proveedor.getFechaRegistro()));
            } else {
                stmt.setNull(6, java.sql.Types.DATE);
            }

            stmt.setBoolean(7, proveedor.isActivo());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        proveedor.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar proveedor: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Actualizar proveedor existente
    public boolean actualizar(Proveedor proveedor) {
        String sql = "UPDATE proveedores SET nombre = ?, telefono = ?, correo = ?, " +
                "direccion = ?, runt = ?, fecha_registro = ?, activo = ? WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, proveedor.getNombre());
            stmt.setString(2, proveedor.getTelefono());
            stmt.setString(3, proveedor.getCorreo());
            stmt.setString(4, proveedor.getDireccion());
            stmt.setString(5, proveedor.getRunt());

            // Verificar si fechaRegistro es null para evitar errores
            if (proveedor.getFechaRegistro() != null) {
                stmt.setDate(6, Date.valueOf(proveedor.getFechaRegistro()));
            } else {
                stmt.setNull(6, java.sql.Types.DATE);
            }

            stmt.setBoolean(7, proveedor.isActivo());
            stmt.setInt(8, proveedor.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar proveedor ID " + proveedor.getId() + ": " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Eliminar (desactivar) proveedor
    public boolean eliminar(int id) {
        String sql = "UPDATE proveedores SET activo = false WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al desactivar proveedor ID " + id + ": " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Obtener proveedores activos
    public List<Proveedor> obtenerActivos() {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT * FROM proveedores WHERE activo = true ORDER BY nombre";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                proveedores.add(mapearProveedor(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener proveedores activos: " + e.getMessage());
            e.printStackTrace();
        }
        return proveedores;
    }

    // Buscar proveedores por nombre
    public List<Proveedor> buscarPorNombre(String nombreBusqueda) {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT * FROM proveedores WHERE nombre LIKE ? ORDER BY nombre";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nombreBusqueda + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    proveedores.add(mapearProveedor(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar proveedores por nombre: " + e.getMessage());
            e.printStackTrace();
        }
        return proveedores;
    }
}

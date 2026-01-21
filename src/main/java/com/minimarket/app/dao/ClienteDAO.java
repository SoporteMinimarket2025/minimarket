package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Cliente;
import com.minimarket.app.modelo.TipoIdentificacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ==========================================================
 * DAO: ClienteDAO
 * ----------------------------------------------------------
 * Gestiona todas las operaciones relacionadas con la tabla
 * "clientes" en la base de datos.
 * ----------------------------------------------------------
 * Funcionalidades:
 *  - Crear, actualizar y eliminar clientes
 *  - Buscar clientes por nombre o identificación
 *  - Obtener clientes activos o genéricos
 *  - Usarse en conjunto con CuentaDAO (para créditos)
 * ==========================================================
 */
public class ClienteDAO {

    /**
     * 🔹 Obtiene una lista con todos los clientes registrados.
     */
    public List<Cliente> obtenerTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(mapearCliente(rs)); // Mapea cada fila del ResultSet
            }
        }
        return lista;
    }

    /**
     * 🔹 Inserta un nuevo cliente en la base de datos.
     */
    public boolean guardar(Cliente c) throws SQLException {
        String sql = """
                INSERT INTO clientes (nombre, apellido, tipo_identificacion, identificacion, telefono, email, fecha_registro, activo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, c.getNombre());
            stmt.setString(2, c.getApellido());
            stmt.setString(3, c.getTipoIdentificacion().name());
            stmt.setString(4, c.getIdentificacion());
            stmt.setString(5, c.getTelefono());
            stmt.setString(6, c.getEmail());
            stmt.setDate(7, Date.valueOf(c.getFechaRegistro()));
            stmt.setBoolean(8, c.isActivo());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * 🔹 Actualiza la información de un cliente existente.
     */
    public boolean actualizar(Cliente c) throws SQLException {
        String sql = """
                UPDATE clientes
                SET nombre=?, apellido=?, tipo_identificacion=?, identificacion=?, telefono=?, email=?, fecha_registro=?, activo=?
                WHERE id=?
                """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, c.getNombre());
            stmt.setString(2, c.getApellido());
            stmt.setString(3, c.getTipoIdentificacion().name());
            stmt.setString(4, c.getIdentificacion());
            stmt.setString(5, c.getTelefono());
            stmt.setString(6, c.getEmail());
            stmt.setDate(7, Date.valueOf(c.getFechaRegistro()));
            stmt.setBoolean(8, c.isActivo());
            stmt.setInt(9, c.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * 🔹 Elimina un cliente por su ID.
     */
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id=?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * 🔹 Busca clientes por identificación o nombre.
     * (Ideal para cuadros de búsqueda en la interfaz)
     */
    public List<Cliente> buscarPorIdentificacionONombre(String texto) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes WHERE identificacion LIKE ? OR nombre LIKE ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, texto + "%");
            stmt.setString(2, texto + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        }
        return lista;
    }

    /**
     * 🔹 Obtiene un cliente por su ID numérico.
     */
    public Cliente obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM clientes WHERE id = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapearCliente(rs);
            }
        }
        return null;
    }

    /**
     * 🔹 Busca un cliente por su número de identificación.
     */
    public Cliente buscarPorIdentificacion(String identificacion) throws SQLException {
        String sql = "SELECT * FROM clientes WHERE identificacion = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, identificacion);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapearCliente(rs);
            }
        }
        return null;
    }

    /**
     * 🔹 Obtiene un cliente genérico ("Consumidor Final").
     * Esto es útil para registrar ventas sin datos del cliente.
     */
    public Cliente obtenerClienteGenerico() throws SQLException {
        String sql = "SELECT * FROM clientes WHERE tipo_identificacion = 'CF' AND identificacion = '9999999999' LIMIT 1";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return mapearCliente(rs);
            }
        }
        return null;
    }

    /**
     * 🔹 Mapea (convierte) un registro de la base de datos a un objeto Cliente.
     */
    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setId(rs.getInt("id"));
        c.setNombre(rs.getString("nombre"));
        c.setApellido(rs.getString("apellido"));
        c.setTipoIdentificacion(TipoIdentificacion.valueOf(rs.getString("tipo_identificacion")));
        c.setIdentificacion(rs.getString("identificacion"));
        c.setTelefono(rs.getString("telefono"));
        c.setEmail(rs.getString("email"));
        c.setFechaRegistro(rs.getDate("fecha_registro").toLocalDate());
        c.setActivo(rs.getBoolean("activo"));
        return c;
    }

    /**
     * 🔹 Obtiene un cliente por su identificación (versión que usa una conexión externa).
     * Esto se utiliza desde CuentaDAO para mantener transacciones abiertas.
     */
    public Cliente obtenerPorIdentificacion(String identificacion, Connection conn) {
        String sql = "SELECT * FROM clientes WHERE identificacion = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, identificacion);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Cliente cliente = new Cliente();
                    cliente.setId(rs.getInt("id"));
                    cliente.setNombre(rs.getString("nombre"));
                    cliente.setIdentificacion(rs.getString("identificacion"));
                    cliente.setTelefono(rs.getString("telefono"));
                    cliente.setEmail(rs.getString("email"));
                    cliente.setActivo(rs.getBoolean("activo"));
                    return cliente;
                }
            }
        } catch (SQLException e) {
            System.err.println("⚠️ Error al obtener cliente por identificación (con conexión): " + e.getMessage());
        }
        return null;
    }
}

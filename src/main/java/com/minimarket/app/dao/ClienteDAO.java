package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Cliente;
import com.minimarket.app.modelo.TipoIdentificacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public List<Cliente> obtenerTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        }
        return lista;
    }

    public boolean guardar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes (nombre, apellido, tipo_identificacion, identificacion, telefono, email, fecha_registro, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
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

    public boolean actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET nombre=?, apellido=?, tipo_identificacion=?, identificacion=?, telefono=?, email=?, fecha_registro=?, activo=? WHERE id=?";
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

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id=?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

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

    public Cliente obtenerClienteGenerico() throws SQLException {
        String sql = "SELECT * FROM clientes WHERE tipo_identificacion = 'CF' AND identificacion = 'CF0001' LIMIT 1";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapearCliente(rs);
            }
        }
        return null;
    }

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
}

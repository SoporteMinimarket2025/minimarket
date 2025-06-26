package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.modelo.Rol;
import com.minimarket.app.modelo.TipoIdentificacion;

import java.sql.*;

public class LoginDAO {

    public Usuario validarLogin(String username, String password) {
        String sql = "SELECT * FROM usuarios WHERE username = ? AND password = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setId(rs.getInt("id"));
                usuario.setTipoIdentificacion(TipoIdentificacion.valueOf(rs.getString("tipo_identificacion")));
                usuario.setIdentificacion(rs.getString("identificacion"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setApellido(rs.getString("apellido"));
                usuario.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
                usuario.setUsername(rs.getString("username"));
                usuario.setPassword(rs.getString("password"));
                usuario.setRol(Rol.valueOf(rs.getString("rol").toUpperCase()));
                usuario.setCorreo(rs.getString("correo"));
                return usuario;
            }

        } catch (SQLException e) {
            System.err.println("Error SQL al validar el login: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Error al convertir ENUM: " + e.getMessage());
        }

        return null;
    }
}


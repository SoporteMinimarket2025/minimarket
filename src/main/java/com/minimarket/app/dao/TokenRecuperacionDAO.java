package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.TokenRecuperacion;

import java.sql.*;
import java.time.LocalDateTime;

public class TokenRecuperacionDAO {

    /**
     * Inserta un nuevo token de recuperación en la base de datos.
     */
    public boolean insertarToken(TokenRecuperacion token) {
        String sql = "INSERT INTO tokens_recuperacion (usuario_id, token, expiracion) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, token.getUsuarioId());
            stmt.setString(2, token.getToken());
            stmt.setTimestamp(3, Timestamp.valueOf(token.getExpiracion()));

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al insertar token: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene un token por su valor.
     */
    public TokenRecuperacion obtenerPorToken(String token) {
        String sql = "SELECT * FROM tokens_recuperacion WHERE token = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, token);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Timestamp ts = rs.getTimestamp("expiracion");
                LocalDateTime expiracion = ts != null ? ts.toLocalDateTime() : null;

                return new TokenRecuperacion(
                        rs.getInt("usuario_id"),
                        rs.getString("token"),
                        expiracion
                );
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener token: " + e.getMessage());
        }

        return null;
    }

    /**
     * Elimina un token por su valor.
     */
    public boolean eliminarToken(String token) {
        String sql = "DELETE FROM tokens_recuperacion WHERE token = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, token);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar token: " + e.getMessage());
            return false;
        }
    }

    /**
     * (Opcional) Elimina todos los tokens expirados.
     */
    public int eliminarTokensExpirados() {
        String sql = "DELETE FROM tokens_recuperacion WHERE expiracion < NOW()";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            return stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar tokens expirados: " + e.getMessage());
            return 0;
        }
    }
}

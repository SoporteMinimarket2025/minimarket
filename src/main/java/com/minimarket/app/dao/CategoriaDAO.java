package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Categoria;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    public void agregarCategoria(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            System.out.println("El nombre de la categoría no puede estar vacío.");
            return;
        }
        String sql = "INSERT INTO categorias (nombre) VALUES (?)";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nombre.trim());
            stmt.executeUpdate();
            System.out.println("Categoría agregada correctamente: " + nombre);
        } catch (SQLException e) {
            System.out.println("Error al agregar la categoría: " + e.getMessage());
        }
    }

    public List<Categoria> listarCategorias() {
        List<Categoria> categorias = new ArrayList<>();
        String sql = "SELECT id, nombre FROM categorias";
        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                categorias.add(new Categoria(rs.getInt("id"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener las categorías: " + e.getMessage());
        }
        return categorias;
    }

    public void actualizarCategoria(String nombreAntiguo, String nombreNuevo) {
        String sql = "UPDATE categorias SET nombre = ? WHERE nombre = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nombreNuevo);
            stmt.setString(2, nombreAntiguo);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al actualizar la categoría: " + e.getMessage());
        }
    }

    public void eliminarCategoria(String nombre) {
        String sql = "DELETE FROM categorias WHERE nombre = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nombre);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al eliminar la categoría: " + e.getMessage());
        }
    }
}
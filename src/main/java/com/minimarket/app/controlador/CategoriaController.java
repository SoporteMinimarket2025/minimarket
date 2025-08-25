// CategoriaController.java
package com.minimarket.app.controlador;

import com.minimarket.app.dao.CategoriaDAO;
import com.minimarket.app.modelo.Categoria;
import java.util.List;
import java.util.Optional;

public class CategoriaController {
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    public void agregarCategoria(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (existeCategoriaPorNombre(nombre)) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }
        categoriaDAO.agregarCategoria(nombre);
    }

    public List<Categoria> obtenerTodasLasCategorias() {
        return categoriaDAO.listarCategorias();
    }

    public Optional<Categoria> buscarCategoriaPorNombreExacto(String nombre) {
        return categoriaDAO.listarCategorias().stream()
                .filter(c -> c.getNombre().equalsIgnoreCase(nombre.trim()))
                .findFirst();
    }

    public boolean existeCategoriaPorNombre(String nombre) {
        return buscarCategoriaPorNombreExacto(nombre).isPresent();
    }

    public void actualizarCategoria(String nombreActual, String nuevoNombre) {
        if (!existeCategoriaPorNombre(nombreActual)) {
            throw new IllegalArgumentException("La categoría a actualizar no existe");
        }
        categoriaDAO.actualizarCategoria(nombreActual, nuevoNombre);
    }

    public void eliminarCategoria(String nombre) {
        if (!existeCategoriaPorNombre(nombre)) {
            throw new IllegalArgumentException("La categoría a eliminar no existe");
        }
        categoriaDAO.eliminarCategoria(nombre);
    }
}
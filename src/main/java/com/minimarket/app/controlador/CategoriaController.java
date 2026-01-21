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
        boolean exito = categoriaDAO.agregarCategoria(nombre);
        if (!exito) {
            throw new RuntimeException("No se pudo agregar la categoría");
        }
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

    public void actualizarCategoria(int idCategoria, String nuevoNombre) {
        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nuevo nombre no puede estar vacío");
        }

        // Verificar que exista la categoría por id
        Optional<Categoria> categoria = categoriaDAO.listarCategorias().stream()
                .filter(c -> c.getId() == idCategoria)
                .findFirst();

        if (categoria.isEmpty()) {
            throw new IllegalArgumentException("La categoría a actualizar no existe");
        }

        if (existeCategoriaPorNombre(nuevoNombre)) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }

        boolean exito = categoriaDAO.actualizarCategoria(idCategoria, nuevoNombre.trim());
        if (!exito) {
            throw new RuntimeException("No se pudo actualizar la categoría");
        }
    }

    public void eliminarCategoria(int idCategoria) {
        // Verificar que exista la categoría por id
        Optional<Categoria> categoria = categoriaDAO.listarCategorias().stream()
                .filter(c -> c.getId() == idCategoria)
                .findFirst();

        if (categoria.isEmpty()) {
            throw new IllegalArgumentException("La categoría a eliminar no existe");
        }

        boolean exito = categoriaDAO.eliminarCategoria(idCategoria);
        if (!exito) {
            throw new RuntimeException("No se pudo eliminar la categoría");
        }
    }
}

package com.minimarket.app.controlador;

import com.minimarket.app.dao.CategoriaDAO;
import com.minimarket.app.modelo.Categoria;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoriaController {
    private final CategoriaDAO categoriaDAO;

    public CategoriaController() {
        this.categoriaDAO = new CategoriaDAO();
    }

    /**
     * Agrega una nueva categoría al sistema
     * @param nombre Nombre de la categoría
     * @throws IllegalArgumentException si el nombre es inválido
     */
    public void agregarCategoria(String nombre) {
        validarNombreCategoria(nombre);

        if (existeCategoriaPorNombre(nombre)) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }

        categoriaDAO.agregarCategoria(nombre.trim());
    }

    /**
     * Obtiene todas las categorías del sistema
     * @return Lista de nombres de categorías
     */
    public List<String> obtenerNombresCategorias() {
        return categoriaDAO.listarCategorias();
    }

    /**
     * Obtiene todas las categorías como objetos Categoria
     * @return Lista de objetos Categoria
     */
    public List<Categoria> obtenerTodasLasCategorias() {
        List<Categoria> categorias = new ArrayList<>();
        List<String> nombres = categoriaDAO.listarCategorias();

        // Asignamos IDs temporales (en una implementación real deberías obtener los IDs reales)
        for (int i = 0; i < nombres.size(); i++) {
            categorias.add(new Categoria(i + 1, nombres.get(i)));
        }

        return categorias;
    }

    /**
     * Actualiza una categoría existente
     * @param nombreActual Nombre actual de la categoría
     * @param nuevoNombre Nuevo nombre para la categoría
     * @throws IllegalArgumentException si los nombres son inválidos
     */
    public void actualizarCategoria(String nombreActual, String nuevoNombre) {
        validarNombreCategoria(nombreActual);
        validarNombreCategoria(nuevoNombre);

        if (!existeCategoriaPorNombre(nombreActual)) {
            throw new IllegalArgumentException("La categoría a actualizar no existe");
        }

        if (existeCategoriaPorNombre(nuevoNombre) && !nombreActual.equalsIgnoreCase(nuevoNombre)) {
            throw new IllegalArgumentException("Ya existe otra categoría con ese nombre");
        }

        categoriaDAO.actualizarCategoria(nombreActual.trim(), nuevoNombre.trim());
    }

    /**
     * Elimina una categoría del sistema
     * @param nombre Nombre de la categoría a eliminar
     * @throws IllegalArgumentException si la categoría no existe
     */
    public void eliminarCategoria(String nombre) {
        validarNombreCategoria(nombre);

        if (!existeCategoriaPorNombre(nombre)) {
            throw new IllegalArgumentException("La categoría a eliminar no existe");
        }

        categoriaDAO.eliminarCategoria(nombre.trim());
    }

    /**
     * Busca una categoría por su nombre exacto
     * @param nombre Nombre exacto de la categoría
     * @return Optional con la categoría si existe
     */
    public Optional<Categoria> buscarCategoriaPorNombreExacto(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return Optional.empty();
        }

        List<String> nombres = categoriaDAO.listarCategorias();
        for (int i = 0; i < nombres.size(); i++) {
            if (nombres.get(i).equalsIgnoreCase(nombre.trim())) {
                return Optional.of(new Categoria(i + 1, nombres.get(i)));
            }
        }
        return Optional.empty();
    }

    /**
     * Busca categorías cuyo nombre contenga el texto especificado
     * @param textoBusqueda Texto a buscar
     * @return Lista de categorías que coinciden
     */
    public List<Categoria> buscarCategoriasPorNombre(String textoBusqueda) {
        if (textoBusqueda == null || textoBusqueda.trim().isEmpty()) {
            return obtenerTodasLasCategorias();
        }

        List<Categoria> resultados = new ArrayList<>();
        List<String> nombres = categoriaDAO.listarCategorias();
        String busqueda = textoBusqueda.trim().toLowerCase();

        for (int i = 0; i < nombres.size(); i++) {
            if (nombres.get(i).toLowerCase().contains(busqueda)) {
                resultados.add(new Categoria(i + 1, nombres.get(i)));
            }
        }

        return resultados;
    }

    // Métodos privados de apoyo

    private void validarNombreCategoria(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío");
        }
        if (nombre.trim().length() > 50) {
            throw new IllegalArgumentException("El nombre no puede exceder los 50 caracteres");
        }
    }

    private boolean existeCategoriaPorNombre(String nombre) {
        List<String> categorias = categoriaDAO.listarCategorias();
        return categorias.stream()
                .anyMatch(c -> c.equalsIgnoreCase(nombre.trim()));
    }
}
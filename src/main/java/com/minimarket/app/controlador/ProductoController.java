package com.minimarket.app.controlador;

import com.minimarket.app.dao.ProductoDAO;
import com.minimarket.app.modelo.Producto;
import javafx.collections.ObservableList;

public class ProductoController {

    private final ProductoDAO productoDAO;

    public ProductoController() {
        this.productoDAO = new ProductoDAO();
    }

    public boolean agregarProducto(Producto producto) {
        return productoDAO.agregarProducto(producto);
    }

    public boolean actualizarProducto(Producto producto) {
        return productoDAO.actualizarProducto(producto);
    }

    public boolean eliminarProducto(int id) {
        return productoDAO.eliminarProducto(id);
    }

    public ObservableList<Producto> obtenerTodos() {
        return productoDAO.obtenerTodos();
    }

    public ObservableList<Producto> buscarPorNombre(String nombre) {
        return productoDAO.buscarPorNombre(nombre);
    }

    // Nuevo método para buscar por código
    public ObservableList<Producto> buscarPorCodigo(String codigo) {
        return productoDAO.buscarPorCodigo(codigo);
    }
}

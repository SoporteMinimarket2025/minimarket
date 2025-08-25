package com.minimarket.app.controlador;

import com.minimarket.app.dao.ProductoDAO;
import com.minimarket.app.modelo.Producto;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProductoController {

    private static final Logger LOGGER = Logger.getLogger(ProductoController.class.getName());
    private final ProductoDAO productoDAO;

    // Constructor
    public ProductoController() {
        this.productoDAO = new ProductoDAO();
    }

    // === CRUD ===
    public boolean agregar(Producto producto) {
        try {
            return productoDAO.agregarProducto(producto);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "❌ Error al agregar producto: " + producto.getNombre(), e);
            return false;
        }
    }

    public boolean actualizar(Producto producto) {
        try {
            return productoDAO.actualizarProducto(producto);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "❌ Error al actualizar producto: " + producto.getNombre(), e);
            return false;
        }
    }

    public boolean eliminar(int id) {
        try {
            return productoDAO.eliminarProducto(id);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "❌ Error al eliminar producto ID " + id, e);
            return false;
        }
    }

    public List<Producto> obtenerTodos() {
        return productoDAO.obtenerTodos();
    }

    public Producto obtenerPorId(int id) {
        return productoDAO.obtenerPorId(id);
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return productoDAO.buscarPorNombre(nombre);
    }

    public List<Producto> obtenerProductosPorVencer(int diasAlerta) {
        return productoDAO.obtenerTodos().stream()
                .filter(p -> {
                    if (p.getFechaVencimiento() == null) return false;
                    return p.getFechaVencimiento().isBefore(java.time.LocalDate.now().plusDays(diasAlerta));
                })
                .toList();
    }

    public List<Producto> obtenerProductosVencidos() {
        return productoDAO.obtenerTodos().stream()
                .filter(p -> {
                    if (p.getFechaVencimiento() == null) return false;
                    return p.getFechaVencimiento().isBefore(java.time.LocalDate.now());
                })
                .toList();
    }

    public boolean descontarStock(int idProducto, int cantidad) {
        return productoDAO.descontarStock(idProducto, cantidad);
    }
}

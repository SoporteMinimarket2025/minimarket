package com.minimarket.app.controlador;

import com.minimarket.app.dao.ProductoDAO;
import com.minimarket.app.modelo.Producto;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProductoController {
    private static final Logger LOGGER = Logger.getLogger(ProductoController.class.getName());
    private final ProductoDAO productoDAO;

    public ProductoController(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    // Métodos para alertas
    public List<Producto> obtenerProductosPorVencer(int diasAlerta) {
        try {
            return productoDAO.obtenerTodos().stream()
                    .filter(p -> p.estaPorVencer(diasAlerta))
                    .toList();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener productos por vencer", e);
            return List.of();
        }
    }

    public List<Producto> obtenerProductosVencidos() {
        try {
            return productoDAO.obtenerTodos().stream()
                    .filter(Producto::estaVencido)
                    .toList();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al obtener productos vencidos", e);
            return List.of();
        }
    }

    // Métodos CRUD actualizados
    public boolean agregar(Producto producto) {
        try {
            return productoDAO.agregarProducto(producto);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al agregar producto: " + producto.getNombre(), e);
            return false;
        }
    }

    // ... (otros métodos CRUD) ...
}
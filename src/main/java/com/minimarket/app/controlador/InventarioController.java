package com.minimarket.app.controlador;

import com.minimarket.app.dao.InventarioDAO;
import com.minimarket.app.modelo.Inventario;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class InventarioController {
    private final InventarioDAO inventarioDAO;

    public InventarioController() {
        this.inventarioDAO = new InventarioDAO();
    }

    // Métodos básicos
    public List<Inventario> obtenerTodosLosProductos() {
        return inventarioDAO.obtenerTodosLosProductos();
    }

    public Inventario obtenerProducto(int idProducto) {
        return inventarioDAO.obtenerProductoPorId(idProducto);
    }

    public boolean agregarProducto(String nombre, String descripcion, int cantidad,
                                   BigDecimal precio, String proveedor, LocalDate fechaVencimiento) {
        Inventario producto = new Inventario();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setCantidad(cantidad);
        producto.setPrecio(precio);
        producto.setProveedor(proveedor);
        producto.setFechaIngreso(LocalDateTime.now());
        producto.setFechaVencimiento(fechaVencimiento);

        return inventarioDAO.insertarProducto(producto);
    }

    public boolean actualizarProducto(int idProducto, String nombre, String descripcion,
                                      int cantidad, BigDecimal precio, String proveedor,
                                      LocalDate fechaVencimiento) {
        Inventario producto = new Inventario();
        producto.setIdProducto(idProducto);
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setCantidad(cantidad);
        producto.setPrecio(precio);
        producto.setProveedor(proveedor);
        producto.setFechaVencimiento(fechaVencimiento);

        return inventarioDAO.actualizarProducto(producto);
    }

    public boolean eliminarProducto(int idProducto) {
        return inventarioDAO.eliminarProducto(idProducto);
    }

    // Métodos avanzados
    public List<Inventario> obtenerProductosProximosAVencer(int dias) {
        return inventarioDAO.obtenerProductosProximosAVencer(dias);
    }

    public List<Inventario> obtenerProductosVencidos() {
        List<Inventario> todos = inventarioDAO.obtenerTodosLosProductos();
        return todos.stream()
                .filter(Inventario::estaVencido)
                .toList();
    }

    public boolean reducirStock(int idProducto, int cantidad) {
        Inventario producto = inventarioDAO.obtenerProductoPorId(idProducto);
        if (producto != null && producto.getCantidad() >= cantidad) {
            producto.reducirStock(cantidad);
            return inventarioDAO.actualizarProducto(producto);
        }
        return false;
    }

    public List<Inventario> buscarPorNombre(String nombre) {
        return inventarioDAO.obtenerTodosLosProductos().stream()
                .filter(p -> p.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .toList();
    }
}
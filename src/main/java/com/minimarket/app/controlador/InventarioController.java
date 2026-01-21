package com.minimarket.app.controlador;

import com.minimarket.app.dao.InventarioDAO;
import com.minimarket.app.modelo.Inventario;
import javafx.collections.ObservableList;

public class InventarioController {

    private final InventarioDAO inventarioDAO = new InventarioDAO();

    /**
     * Obtiene todos los registros del inventario.
     */
    public ObservableList<Inventario> listarInventario() {
        return inventarioDAO.obtenerInventario();
    }

    /**
     * Agrega un nuevo registro de inventario.
     */
    public boolean agregarInventario(Inventario inventario) {
        if (inventario.getProductoId() <= 0 || inventario.getCantidad() < 0) {
            System.err.println("Datos de inventario inválidos. Asegúrate que producto y cantidad estén correctos.");
            return false;
        }
        return inventarioDAO.insertarInventario(inventario);
    }

    /**
     * Actualiza un registro existente del inventario.
     */
    public boolean actualizarInventario(Inventario inventario) {
        if (inventario.getId() <= 0) {
            System.err.println("ID de inventario inválido.");
            return false;
        }
        return inventarioDAO.actualizarInventario(inventario);
    }

    /**
     * Elimina un registro del inventario.
     */
    public boolean eliminarInventario(int idInventario) {
        return inventarioDAO.eliminarInventario(idInventario);
    }

    /**
     * Aumenta el stock de un producto.
     */
    public boolean aumentarStock(int productoId, int cantidad) {
        return inventarioDAO.aumentarStock(productoId, cantidad);
    }

    /**
     * Reduce el stock de un producto.
     */
    public boolean reducirStock(int productoId, int cantidad) {
        return inventarioDAO.reducirStock(productoId, cantidad);
    }

    /**
     * Busca registros del inventario por nombre de producto.
     */
    public ObservableList<Inventario> buscarPorNombre(String nombre) {
        return inventarioDAO.buscarPorNombre(nombre);
    }

    /**
     * Filtra productos vencidos o próximos a vencer.
     */
    public ObservableList<Inventario> filtrarVencidos() {
        return inventarioDAO.obtenerVencidos();
    }
}

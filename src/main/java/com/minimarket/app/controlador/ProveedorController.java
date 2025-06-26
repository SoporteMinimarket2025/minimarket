package com.minimarket.app.controlador;

import com.minimarket.app.dao.ProveedorDAO;
import com.minimarket.app.modelo.Proveedor;

import java.time.LocalDate;
import java.util.List;

public class ProveedorController {
    private final ProveedorDAO proveedorDAO;

    public ProveedorController() {
        this.proveedorDAO = new ProveedorDAO();
    }

    // Obtener todos los proveedores
    public List<Proveedor> obtenerTodosProveedores() {
        return proveedorDAO.obtenerTodos();
    }

    // Obtener proveedor por ID
    public Proveedor obtenerProveedor(int id) {
        return proveedorDAO.obtenerPorId(id);
    }

    // Crear nuevo proveedor
    public boolean crearProveedor(String nombre, String telefono, String correo,
                                  String direccion, String runt) {
        Proveedor nuevo = new Proveedor();
        nuevo.setNombre(nombre);
        nuevo.setTelefono(telefono);
        nuevo.setCorreo(correo);
        nuevo.setDireccion(direccion);
        nuevo.setRunt(runt);

        return proveedorDAO.insertar(nuevo);
    }

    // Actualizar proveedor
    public boolean actualizarProveedor(int id, String nombre, String telefono,
                                       String correo, String direccion, String runt,
                                       boolean activo) {
        Proveedor actualizado = new Proveedor();
        actualizado.setId(id);
        actualizado.setNombre(nombre);
        actualizado.setTelefono(telefono);
        actualizado.setCorreo(correo);
        actualizado.setDireccion(direccion);
        actualizado.setRunt(runt);
        actualizado.setActivo(activo);

        return proveedorDAO.actualizar(actualizado);
    }

    // Desactivar proveedor
    public boolean desactivarProveedor(int id) {
        return proveedorDAO.eliminar(id);
    }

    // Obtener proveedores activos
    public List<Proveedor> obtenerProveedoresActivos() {
        return proveedorDAO.obtenerActivos();
    }

    // Buscar proveedores por nombre
    public List<Proveedor> buscarProveedores(String nombre) {
        return proveedorDAO.buscarPorNombre(nombre);
    }

    // Validar RUT/RUN (ejemplo para Chile)
    public boolean validarRunt(String runt) {
        // Implementación básica de validación
        return runt != null && runt.length() >= 8 && runt.matches("\\d+");
    }
}

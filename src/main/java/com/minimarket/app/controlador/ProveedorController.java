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

    /**
     * Obtiene todos los proveedores, activos e inactivos.
     * @return lista de proveedores
     */
    public List<Proveedor> obtenerTodosProveedores() {
        return proveedorDAO.obtenerTodos();
    }

    /**
     * Obtiene un proveedor por su ID.
     * @param id identificador del proveedor
     * @return proveedor o null si no existe
     */
    public Proveedor obtenerProveedor(int id) {
        return proveedorDAO.obtenerPorId(id);
    }

    /**
     * Crea un nuevo proveedor.
     * La fecha de registro se puede asignar aquí si quieres usar la fecha actual.
     * @param nombre nombre del proveedor
     * @param telefono teléfono del proveedor
     * @param correo correo electrónico
     * @param direccion dirección física
     * @param runt registro único nacional tributario o similar
     * @return true si se insertó correctamente
     */
    public boolean crearProveedor(String nombre, String telefono, String correo,
                                  String direccion, String runt) {
        Proveedor nuevo = new Proveedor();
        nuevo.setNombre(nombre);
        nuevo.setTelefono(telefono);
        nuevo.setCorreo(correo);
        nuevo.setDireccion(direccion);
        nuevo.setRunt(runt);

        // Se asigna la fecha de registro actual al crear proveedor
        nuevo.setFechaRegistro(LocalDate.now());

        // Por defecto un proveedor nuevo está activo
        nuevo.setActivo(true);

        return proveedorDAO.insertar(nuevo);
    }

    /**
     * Actualiza un proveedor existente.
     * @param id ID del proveedor a actualizar
     * @param nombre nombre nuevo
     * @param telefono teléfono nuevo
     * @param correo correo nuevo
     * @param direccion dirección nueva
     * @param runt nuevo runt
     * @param activo estado activo/inactivo
     * @return true si se actualizó correctamente
     */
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

        // La fecha de registro normalmente no se actualiza aquí

        return proveedorDAO.actualizar(actualizado);
    }

    /**
     * Desactiva un proveedor (no lo elimina físicamente).
     * @param id ID del proveedor
     * @return true si se desactivó correctamente
     */
    public boolean desactivarProveedor(int id) {
        return proveedorDAO.eliminar(id);
    }

    /**
     * Obtiene solo los proveedores activos.
     * @return lista de proveedores activos
     */
    public List<Proveedor> obtenerProveedoresActivos() {
        return proveedorDAO.obtenerActivos();
    }

    /**
     * Busca proveedores cuyo nombre contiene el texto dado.
     * @param nombre texto de búsqueda
     * @return lista de proveedores que coinciden
     */
    public List<Proveedor> buscarProveedores(String nombre) {
        return proveedorDAO.buscarPorNombre(nombre);
    }

    /**
     * Valida un RUT/RUN básico (ejemplo para Chile).
     * Solo verifica longitud y que sean dígitos.
     * @param runt RUT/RUN a validar
     * @return true si es válido
     */
    public boolean validarRunt(String runt) {
        return runt != null && runt.length() >= 8 && runt.matches("\\d+");
    }
}

package com.minimarket.app.controlador;

import com.minimarket.app.dao.DevolucionesDAO;
import com.minimarket.app.modelo.Devoluciones;
import javafx.collections.ObservableList;

/**
 * CONTROLLER: DEVOLUCIONES
 *
 * Función principal:
 * - Actúa como intermediario entre la VISTA y el DAO
 * - NO contiene lógica de negocio pesada
 * - Solo delega operaciones al DAO
 *
 * NOTA IMPORTANTE:
 * - El cálculo de inventario, validaciones y monto
 *   se realizan en el DAO
 */
public class DevolucionesController {

    /** Acceso a datos */
    private final DevolucionesDAO dao;

    /** Constructor */
    public DevolucionesController() {
        this.dao = new DevolucionesDAO();
    }

    // =====================================================
    // 1. LISTAR TODAS LAS DEVOLUCIONES REGISTRADAS
    // =====================================================
    /**
     * Obtiene todas las devoluciones del sistema
     *
     * @return ObservableList de devoluciones
     */
    public ObservableList<Devoluciones> obtenerDevoluciones() {
        return dao.obtenerDevoluciones();
    }

    // =====================================================
    // 2. BUSCAR PRODUCTOS DE UNA VENTA POR IDENTIFICACIÓN
    // =====================================================
    /**
     * Devuelve TODOS los productos vendidos en una venta,
     * usando la identificación del cliente o número de factura.
     *
     * IMPORTANTE:
     * - Retorna una LISTA
     * - Cada elemento representa un producto vendido
     *
     * @param identificacion identificación del cliente
     * @return lista de productos vendidos
     */
    public ObservableList<Devoluciones> buscarProductosVentaPorIdentificacion(String identificacion) {
        return dao.buscarProductosVentaPorIdentificacion(identificacion);
    }

    // =====================================================
    // 3. REGISTRAR UNA DEVOLUCIÓN
    // =====================================================
    /**
     * Registra una devolución en el sistema.
     *
     * El objeto devolucion debe contener:
     * - idVenta
     * - idDetalle
     * - idProducto
     * - cantidad devuelta
     * - motivo
     * - idCliente
     * - idUsuario
     * - idFactura
     * - monto
     *
     * VALIDACIONES IMPORTANTES (hechas en DAO):
     * - No devolver más de lo vendido
     * - Actualizar inventario
     * - Registrar monto devuelto
     *
     * @param devolucion objeto Devoluciones
     * @return null si fue exitoso, mensaje de error si falla
     */
    public String registrarDevolucion(Devoluciones devolucion) {
        return dao.registrarDevolucion(devolucion);
    }

    // =====================================================
    // 4. ELIMINAR DEVOLUCIÓN
    // =====================================================
    /**
     * Elimina una devolución registrada.
     *
     * IMPORTANTE:
     * - Revierte el inventario
     * - Revierte el monto devuelto
     *
     * @param idDevolucion id de la devolución
     * @return null si fue exitoso, mensaje de error si falla
     */
    public String eliminarDevolucion(int idDevolucion) {
        return dao.eliminarDevolucion(idDevolucion);
    }

    // =====================================================
    // 5. CONSULTAR DEVOLUCIONES PREVIAS POR PRODUCTO
    // =====================================================
    /**
     * Obtiene la cantidad total devuelta previamente
     * para un producto específico de una venta.
     *
     * Se usa para validar que no se devuelva
     * más de lo que fue vendido.
     *
     * @param idDetalle detalle de venta
     * @return cantidad devuelta previamente
     */
    public int obtenerCantidadDevolucionesPrevias(int idDetalle) {
        return dao.obtenerCantidadDevolucionesPrevias(idDetalle);
    }
}

package com.minimarket.app.controlador;

import com.minimarket.app.dao.DetalleVentaDAO;
import com.minimarket.app.modelo.DetalleVenta;

import java.math.BigDecimal;
import java.util.List;

public class DetalleVentaController {

    private final DetalleVentaDAO detalleVentaDAO;

    public DetalleVentaController() {
        this.detalleVentaDAO = new DetalleVentaDAO();
    }

    // ---------------------
    // Agregar detalle
    // ---------------------
    public boolean agregarDetalleVenta(int idVenta, int idProducto, int cantidad, BigDecimal precioUnitario) {
        try {
            DetalleVenta detalle = new DetalleVenta();
            detalle.setVentaId(idVenta);
            detalle.setProductoId(idProducto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioUnitario);
            detalle.calcularSubtotal();

            return detalleVentaDAO.insertarDetalleVenta(detalle);
        } catch (Exception e) {
            System.err.println("❌ Error al agregar detalle de venta: " + e.getMessage());
            return false;
        }
    }

    // ---------------------
    // Obtener detalles por venta
    // ---------------------
    public List<DetalleVenta> obtenerDetallesDeVenta(int idVenta) {
        return detalleVentaDAO.obtenerDetallesPorVenta(idVenta);
    }

    // ---------------------
    // Actualizar detalle existente
    // ---------------------
    public boolean actualizarDetalle(DetalleVenta detalle) {
        try {
            detalle.calcularSubtotal(); // aseguro subtotal actualizado
            return detalleVentaDAO.actualizarDetalleVenta(detalle);
        } catch (Exception e) {
            System.err.println("❌ Error al actualizar detalle: " + e.getMessage());
            return false;
        }
    }

    // ---------------------
    // Eliminar detalle por ID
    // ---------------------
    public boolean eliminarDetalle(int idDetalle) {
        try {
            return detalleVentaDAO.eliminarDetalleVenta(idDetalle);
        } catch (Exception e) {
            System.err.println("❌ Error al eliminar detalle: " + e.getMessage());
            return false;
        }
    }

    // ---------------------
    // Calcular total de la venta
    // ---------------------
    public BigDecimal calcularTotalVenta(int idVenta) {
        List<DetalleVenta> detalles = obtenerDetallesDeVenta(idVenta);
        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVenta detalle : detalles) {
            total = total.add(detalle.getSubtotal());
        }

        return total;
    }

    // ---------------------
    // Crear un detalle vacío (para limpiar formularios)
    // ---------------------
    public DetalleVenta crearDetalleVacio() {
        return new DetalleVenta();
    }
}

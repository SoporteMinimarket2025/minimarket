package com.minimarket.app.controlador;

import com.minimarket.app.dao.FacturaDetalleDAO;
import com.minimarket.app.modelo.FacturaDetalle;

import java.util.List;

public class FacturaDetalleController {

    private final FacturaDetalleDAO facturaDetalleDAO = new FacturaDetalleDAO();

    // Obtener lista de detalles por factura
    public List<FacturaDetalle> obtenerDetallesPorFactura(int idFactura) {
        return facturaDetalleDAO.obtenerDetallesPorFactura(idFactura);
    }

    // Agregar un detalle nuevo
    public boolean agregarDetalle(FacturaDetalle detalle) {
        detalle.calcularSubtotal();
        return facturaDetalleDAO.agregarDetalle(detalle);
    }

    // Actualizar un detalle existente
    public boolean actualizarDetalle(FacturaDetalle detalle) {
        detalle.calcularSubtotal();
        return facturaDetalleDAO.actualizarDetalle(detalle);
    }

    // Eliminar un detalle por id
    public boolean eliminarDetalle(int idDetalle) {
        return facturaDetalleDAO.eliminarDetalle(idDetalle);
    }
}

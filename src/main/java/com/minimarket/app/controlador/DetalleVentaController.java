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

    public boolean agregarDetalleVenta(int idVenta, int idProducto, int cantidad, BigDecimal precioUnitario) {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setIdVenta(idVenta);
        detalle.setIdProducto(idProducto);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(precioUnitario);
        detalle.calcularSubtotal();

        return detalleVentaDAO.insertarDetalleVenta(detalle);
    }

    public List<DetalleVenta> obtenerDetallesDeVenta(int idVenta) {
        return detalleVentaDAO.obtenerDetallesPorVenta(idVenta);
    }

    public boolean eliminarDetalle(int idDetalle) {
        return detalleVentaDAO.eliminarDetalleVenta(idDetalle);
    }

    public BigDecimal calcularTotalVenta(int idVenta) {
        List<DetalleVenta> detalles = obtenerDetallesDeVenta(idVenta);
        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVenta detalle : detalles) {
            total = total.add(detalle.getSubtotal());
        }

        return total;
    }
}

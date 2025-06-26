package com.minimarket.app.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Venta {
    private int idVenta;
    private LocalDateTime fecha;
    private BigDecimal total;
    private List<DetalleVenta> detalles = new ArrayList<>();

    // Constructores, getters y setters básicos...

    public void agregarDetalle(DetalleVenta detalle) {
        if (detalle != null) {
            detalle.setIdVenta(this.idVenta);
            this.detalles.add(detalle);
        }
    }

    // Getters y Setters
    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
        // Actualizar el idVenta en todos los detalles
        if (this.detalles != null) {
            this.detalles.forEach(d -> d.setIdVenta(idVenta));
        }
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<DetalleVenta> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleVenta> detalles) {
        this.detalles = detalles;
        if (this.detalles != null) {
            this.detalles.forEach(d -> d.setIdVenta(this.idVenta));
        }
    }
}
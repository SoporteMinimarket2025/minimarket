package com.minimarket.app.modelo;

import java.util.Date;

public class Factura {
    private int idFactura;
    private Date fecha;
    private double total;

    // Constructor vacío
    public Factura() {
    }

    // Constructor con parámetros
    public Factura(int idFactura, Date fecha, double total) {
        this.idFactura = idFactura;
        this.fecha = fecha;
        this.total = total;
    }

    // Getters y Setters
    public int getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(int idFactura) {
        this.idFactura = idFactura;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    // Método toString para depuración
    @Override
    public String toString() {
        return "Factura{" +
                "idFactura=" + idFactura +
                ", fecha=" + fecha +
                ", total=" + total +
                '}';
    }
}

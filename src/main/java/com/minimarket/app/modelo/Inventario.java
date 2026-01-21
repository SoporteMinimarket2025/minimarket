package com.minimarket.app.modelo;

import java.time.LocalDate;

public class Inventario {

    private int id;
    private int productoId;
    private String codigoProducto;     // Código del producto (solo para mostrar)
    private String nombreProducto;
    private int cantidad;
    private LocalDate fechaVencimiento;
    private LocalDate fechaEntrada;

    public Inventario() {}

    public Inventario(int id, int productoId, String codigoProducto, String nombreProducto, int cantidad,
                      LocalDate fechaVencimiento, LocalDate fechaEntrada) {
        this.id = id;
        this.productoId = productoId;
        this.codigoProducto = codigoProducto;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.fechaVencimiento = fechaVencimiento;
        this.fechaEntrada = fechaEntrada;
    }

    // Getters y Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(String codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public LocalDate getFechaEntrada() {
        return fechaEntrada;
    }

    public void setFechaEntrada(LocalDate fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    @Override
    public String toString() {
        return nombreProducto + " (Código: " + codigoProducto + ", Stock: " + cantidad + ")";
    }
}

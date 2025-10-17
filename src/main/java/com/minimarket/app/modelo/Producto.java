package com.minimarket.app.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Producto {
    private int id;
    private String nombre;
    private BigDecimal precio; // ✅ CAMBIADO de double a BigDecimal
    private int stock;
    private Categoria categoria;
    private LocalDate fechaVencimiento;
    private LocalDate fechaEntrada;

    public Producto() {}

    public Producto(int id, String nombre, BigDecimal precio, int stock, Categoria categoria,
                    LocalDate fechaVencimiento, LocalDate fechaEntrada) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.categoria = categoria;
        this.fechaVencimiento = fechaVencimiento;
        this.fechaEntrada = fechaEntrada;
    }

    // === Getters y Setters ===

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdProducto() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() { // ✅ ahora BigDecimal
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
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

    // === Métodos de vencimiento ===

    public boolean estaVencido() {
        return fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now());
    }

    public boolean estaPorVencer(int dias) {
        if (fechaVencimiento == null) return false;
        LocalDate hoy = LocalDate.now();
        return !fechaVencimiento.isBefore(hoy) && !fechaVencimiento.isAfter(hoy.plusDays(dias));
    }

    @Override
    public String toString() {
        return nombre + " - $" + (precio != null ? precio.toPlainString() : "0.00");
    }
}

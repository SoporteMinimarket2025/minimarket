package com.minimarket.app.modelo;

import java.time.LocalDate;

public class Producto {
    private int id;
    private String nombre;
    private double precio;
    private int stock;
    private String codigoBarras;
    private Categoria categoria;
    private LocalDate fechaVencimiento;

    // Constructor usando setters para validación
    public Producto(int id, String nombre, double precio, int stock,
                    String codigoBarras, Categoria categoria, LocalDate fechaVencimiento) {
        this.id = id;
        setNombre(nombre);
        setPrecio(precio);
        setStock(stock);
        setCodigoBarras(codigoBarras);  // Ahora existe
        setCategoria(categoria);
        setFechaVencimiento(fechaVencimiento);
    }

    // Getters y Setters completos
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.stock = stock;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        if (codigoBarras == null || codigoBarras.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de barras no puede estar vacío");
        }
        this.codigoBarras = codigoBarras;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("La categoría no puede ser nula");
        }
        this.categoria = categoria;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        // Puede ser null (para productos no perecederos)
        this.fechaVencimiento = fechaVencimiento;
    }

    // Métodos de negocio para vencimientos
    public boolean estaPorVencer(int diasAlerta) {
        if (fechaVencimiento == null) return false;
        LocalDate hoy = LocalDate.now();
        return !hoy.isAfter(fechaVencimiento) &&
                hoy.plusDays(diasAlerta).isAfter(fechaVencimiento);
    }

    public boolean estaVencido() {
        return fechaVencimiento != null &&
                LocalDate.now().isAfter(fechaVencimiento);
    }

    @Override
    public String toString() {
        return String.format(
                "Producto [ID: %d, Nombre: %s, Precio: %.2f, Stock: %d, Vence: %s]",
                id, nombre, precio, stock,
                fechaVencimiento != null ? fechaVencimiento.toString() : "No aplica"
        );
    }
}
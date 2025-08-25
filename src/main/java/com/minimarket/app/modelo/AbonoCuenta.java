package com.minimarket.app.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AbonoCuenta {
    private int id;
    private int idCuenta;
    private BigDecimal monto;
    private LocalDate fecha;
    private String descripcion;

    public AbonoCuenta() {
    }

    // Constructor sin ID (para nuevos registros)
    public AbonoCuenta(int idCuenta, BigDecimal monto, LocalDate fecha, String descripcion) {
        this.idCuenta = idCuenta;
        this.monto = monto;
        this.fecha = fecha;
        this.descripcion = descripcion;
    }

    // Constructor con ID (para actualizar registros)
    public AbonoCuenta(int id, int idCuenta, BigDecimal monto, LocalDate fecha, String descripcion) {
        this.id = id;
        this.idCuenta = idCuenta;
        this.monto = monto;
        this.fecha = fecha;
        this.descripcion = descripcion;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}

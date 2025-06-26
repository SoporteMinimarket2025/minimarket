package com.minimarket.app.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Devoluciones {
    // Atributos
    private int id;
    private int ventaId;
    private int productoId;
    private int cantidad;
    private String motivo;
    private LocalDateTime fechaDevolucion;
    private String estado;
    private BigDecimal montoReembolso;
    private String comentarios;

    // Constructor
    public Devoluciones(int id, int ventaId, int productoId, int cantidad,
                        String motivo, LocalDateTime fechaDevolucion,
                        String estado, BigDecimal montoReembolso, String comentarios) {
        this.id = id;
        this.ventaId = ventaId;
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.motivo = motivo;
        this.fechaDevolucion = fechaDevolucion;
        this.estado = estado;
        this.montoReembolso = montoReembolso;
        this.comentarios = comentarios;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public int getVentaId() {
        return ventaId;
    }

    public int getProductoId() {
        return productoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getMotivo() {
        return motivo;
    }

    public LocalDateTime getFechaDevolucion() {
        return fechaDevolucion;
    }

    public String getEstado() {
        return estado;
    }

    public BigDecimal getMontoReembolso() {
        return montoReembolso;
    }

    public String getComentarios() {
        return comentarios;
    }

    // Setters (opcionales, según necesites)
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    // ... otros setters
}
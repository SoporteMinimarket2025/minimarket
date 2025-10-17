package com.minimarket.app.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Devoluciones {
    private int id;
    private int ventaId;
    private int productoId;
    private int cantidad;
    private String motivo;
    private LocalDateTime fechaDevolucion;
    private String estado;
    private BigDecimal montoReembolso;
    private String comentarios;

    // 🔹 Nuevos campos para mostrar en la vista
    private Integer factura;         // Número de factura asociado
    private String cedulaCliente;    // Cédula del cliente asociado

    public Devoluciones() {
    }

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

    // Getters
    public int getId() { return id; }
    public int getVentaId() { return ventaId; }
    public int getProductoId() { return productoId; }
    public int getCantidad() { return cantidad; }
    public String getMotivo() { return motivo; }
    public LocalDateTime getFechaDevolucion() { return fechaDevolucion; }
    public String getEstado() { return estado; }
    public BigDecimal getMontoReembolso() { return montoReembolso; }
    public String getComentarios() { return comentarios; }

    // 🔹 Getters de los nuevos campos
    public Integer getFactura() { return factura; }
    public String getCedulaCliente() { return cedulaCliente; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setVentaId(int ventaId) { this.ventaId = ventaId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public void setFechaDevolucion(LocalDateTime fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setMontoReembolso(BigDecimal montoReembolso) { this.montoReembolso = montoReembolso; }
    public void setComentarios(String comentarios) { this.comentarios = comentarios; }

    // 🔹 Setters de los nuevos campos
    public void setFactura(Integer factura) { this.factura = factura; }
    public void setCedulaCliente(String cedulaCliente) { this.cedulaCliente = cedulaCliente; }
}

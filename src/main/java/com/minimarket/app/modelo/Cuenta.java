package com.minimarket.app.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Cuenta {

    private int idCuenta;
    private int clienteId;
    private BigDecimal saldo;
    private boolean permitidoCredito;
    private LocalDateTime fechaActualizacion;

    // Constructor por defecto con valores iniciales
    public Cuenta() {
        this.saldo = BigDecimal.ZERO;
        this.permitidoCredito = true;
        this.fechaActualizacion = LocalDateTime.now();
    }

    // Getters y setters
    public int getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public int getClienteId() {
        return clienteId;
    }

    public void setClienteId(int clienteId) {
        this.clienteId = clienteId;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public boolean isPermitidoCredito() {
        return permitidoCredito;
    }

    public void setPermitidoCredito(boolean permitidoCredito) {
        this.permitidoCredito = permitidoCredito;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    @Override
    public String toString() {
        return "Cuenta{" +
                "idCuenta=" + idCuenta +
                ", clienteId=" + clienteId +
                ", saldo=" + saldo +
                ", permitidoCredito=" + permitidoCredito +
                ", fechaActualizacion=" + fechaActualizacion +
                '}';
    }
}

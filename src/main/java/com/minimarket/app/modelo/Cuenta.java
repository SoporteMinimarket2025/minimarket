// Cuenta.java
package com.minimarket.app.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Cuenta {
    private Integer idCuenta;
    private Integer clienteId;
    private BigDecimal saldo;
    private boolean permitidoCredito;
    private LocalDateTime fechaActualizacion;

    public Integer getIdCuenta() { return idCuenta; }
    public void setIdCuenta(Integer idCuenta) { this.idCuenta = idCuenta; }
    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }
    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    public boolean isPermitidoCredito() { return permitidoCredito; }
    public void setPermitidoCredito(boolean permitidoCredito) { this.permitidoCredito = permitidoCredito; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}

package com.minimarket.app.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MovimientoCuenta {

    private int idMovimiento;
    private int cuentaId;
    private TipoMovimiento tipo; // Cambiado a enum
    private BigDecimal monto;
    private LocalDateTime fecha;
    private String observacion;

    public MovimientoCuenta() {
        this.fecha = LocalDateTime.now();
    }

    public MovimientoCuenta(int cuentaId, TipoMovimiento tipo, BigDecimal monto, String observacion) {
        this.cuentaId = cuentaId;
        this.tipo = tipo;
        this.monto = monto;
        this.observacion = observacion;
        this.fecha = LocalDateTime.now();
    }

    public int getIdMovimiento() {
        return idMovimiento;
    }

    public void setIdMovimiento(int idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public int getCuentaId() {
        return cuentaId;
    }

    public void setCuentaId(int cuentaId) {
        this.cuentaId = cuentaId;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimiento tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    @Override
    public String toString() {
        return "MovimientoCuenta{" +
                "idMovimiento=" + idMovimiento +
                ", cuentaId=" + cuentaId +
                ", tipo=" + tipo +
                ", monto=" + monto +
                ", fecha=" + fecha +
                ", observacion='" + observacion + '\'' +
                '}';
    }
}

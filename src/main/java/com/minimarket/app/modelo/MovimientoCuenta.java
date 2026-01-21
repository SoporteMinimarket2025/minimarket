package com.minimarket.app.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MovimientoCuenta {

    private Integer idMovimiento; // id_movimiento
    private Integer cuentaId;     // cuenta_id
    private TipoMovimiento tipo;  // ahora es enum TipoMovimiento
    private String origen;        // puede quedar String o enum (según tú prefieras)
    private BigDecimal monto;
    private LocalDateTime fecha;
    private String observacion;

    // Getters y setters

    public Integer getIdMovimiento() {
        return idMovimiento;
    }

    public void setIdMovimiento(Integer idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public Integer getCuentaId() {
        return cuentaId;
    }

    public void setCuentaId(Integer cuentaId) {
        this.cuentaId = cuentaId;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimiento tipo) {
        this.tipo = tipo;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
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
}

package com.minimarket.app.modelo;

import java.math.BigDecimal;

public class Cuenta {
    private int idCuenta;
    private String nombreTitular;
    private BigDecimal saldo;

    // Constructor vacío
    public Cuenta() {
    }

    // Constructor con parámetros
    public Cuenta(int idCuenta, String nombreTitular, BigDecimal saldo) {
        this.idCuenta = idCuenta;
        this.nombreTitular = nombreTitular;
        this.saldo = saldo;
    }

    // Getters y Setters
    public int getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public String getNombreTitular() {
        return nombreTitular;
    }

    public void setNombreTitular(String nombreTitular) {
        this.nombreTitular = nombreTitular;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    // Método para actualizar saldo después de un abono
    public void abonar(BigDecimal monto) {
        if (monto.compareTo(BigDecimal.ZERO) > 0) {
            this.saldo = this.saldo.add(monto);
        }
    }

    // Método para mostrar información
    @Override
    public String toString() {
        return "Cuenta{" +
                "idCuenta=" + idCuenta +
                ", nombreTitular='" + nombreTitular + '\'' +
                ", saldo=" + saldo +
                '}';
    }
}
package com.minimarket.app.modelo;

public class FacturaElectronica {
    private int idFacturaElectronica;
    private int idFactura;
    private String codigoAutorizacion;

    // Constructor vacío
    public FacturaElectronica() {
    }

    // Constructor con parámetros
    public FacturaElectronica(int idFacturaElectronica, int idFactura, String codigoAutorizacion) {
        this.idFacturaElectronica = idFacturaElectronica;
        this.idFactura = idFactura;
        setCodigoAutorizacion(codigoAutorizacion);  // Usar setter para validación
    }

    // Getters y Setters
    public int getIdFacturaElectronica() {
        return idFacturaElectronica;
    }

    public void setIdFacturaElectronica(int idFacturaElectronica) {
        this.idFacturaElectronica = idFacturaElectronica;
    }

    public int getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(int idFactura) {
        this.idFactura = idFactura;
    }

    public String getCodigoAutorizacion() {
        return codigoAutorizacion;
    }

    // Validación del código de autorización
    public void setCodigoAutorizacion(String codigoAutorizacion) {
        if (codigoAutorizacion == null || codigoAutorizacion.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de autorización no puede estar vacío");
        }
        this.codigoAutorizacion = codigoAutorizacion;
    }

    // Método toString para depuración
    @Override
    public String toString() {
        return "FacturaElectronica{" +
                "idFacturaElectronica=" + idFacturaElectronica +
                ", idFactura=" + idFactura +
                ", codigoAutorizacion='" + codigoAutorizacion + '\'' +
                '}';
    }
}


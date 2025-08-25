package com.minimarket.app.modelo;

import java.sql.Date;

public class Factura {

    private int idFactura;
    private Date fecha;
    private double total;
    private TipoFactura tipo;
    private int idCliente;
    private Cliente cliente; // Asociación

    public Factura() {
    }

    public Factura(int idFactura, Date fecha, double total, TipoFactura tipo, int idCliente) {
        this.idFactura = idFactura;
        this.fecha = fecha;
        this.total = total;
        this.tipo = tipo;
        this.idCliente = idCliente;
    }

    public int getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(int idFactura) {
        this.idFactura = idFactura;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public TipoFactura getTipo() {
        return tipo;
    }

    public void setTipo(TipoFactura tipo) {
        this.tipo = tipo;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    // ✔️ Útil para ComboBox o tabla
    public String getNombreCliente() {
        return (cliente != null)
                ? cliente.getNombre() + " " + cliente.getApellido()
                : "";
    }

    @Override
    public String toString() {
        return "Factura #" + idFactura + " - Cliente: " + getNombreCliente();
    }
}

package com.minimarket.app.modelo;

import java.time.LocalDate;
import java.math.BigDecimal;

public class Factura {

    private int idFactura;
    private Integer idCliente;       // nullable
    private LocalDate fecha;
    private BigDecimal total;
    private TipoFactura tipo;
    private Integer codigo;          // nullable
    private Cliente cliente;         // asociación opcional

    public Factura() {}

    public Factura(int idFactura, Integer idCliente, LocalDate fecha, BigDecimal total, TipoFactura tipo, Integer codigo) {
        this.idFactura = idFactura;
        this.idCliente = idCliente;
        this.fecha = fecha;
        this.total = total;
        this.tipo = tipo;
        this.codigo = codigo;
    }

    public int getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(int idFactura) {
        this.idFactura = idFactura;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public TipoFactura getTipo() {
        return tipo;
    }

    public void setTipo(TipoFactura tipo) {
        this.tipo = tipo;
    }

    public Integer getCodigo() {
        return codigo;
    }

    public void setCodigo(Integer codigo) {
        this.codigo = codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getNombreCliente() {
        return (cliente != null)
                ? cliente.getNombre() + " " + cliente.getApellido()
                : "Sin cliente";
    }

    @Override
    public String toString() {
        return "Factura #" + idFactura + " - Cliente: " + getNombreCliente();
    }
}

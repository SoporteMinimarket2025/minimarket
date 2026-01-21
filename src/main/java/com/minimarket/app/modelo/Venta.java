package com.minimarket.app.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Venta {

    private Integer idVenta;
    private Integer clienteId;
    private Integer usuarioId;
    private LocalDateTime fecha;
    private BigDecimal total;
    private BigDecimal pagoRecibido;
    private boolean pagada;
    private FormaPago formaPago;
    private Integer idFactura;
    private String rutaTicket;
    private List<DetalleVenta> detalles;

    // Getters y setters

    public Integer getIdVenta() { return idVenta; }
    public void setIdVenta(Integer idVenta) { this.idVenta = idVenta; }

    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }

    public Integer getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public BigDecimal getPagoRecibido() { return pagoRecibido; }
    public void setPagoRecibido(BigDecimal pagoRecibido) { this.pagoRecibido = pagoRecibido; }

    public boolean isPagada() { return pagada; }
    public void setPagada(boolean pagada) { this.pagada = pagada; }

    public FormaPago getFormaPago() { return formaPago; }
    public void setFormaPago(FormaPago formaPago) { this.formaPago = formaPago; }

    public Integer getIdFactura() { return idFactura; }
    public void setIdFactura(Integer idFactura) { this.idFactura = idFactura; }

    public String getRutaTicket() { return rutaTicket; }
    public void setRutaTicket(String rutaTicket) { this.rutaTicket = rutaTicket; }

    public List<DetalleVenta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) { this.detalles = detalles; }
}

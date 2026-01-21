package com.minimarket.app.modelo;

import javafx.beans.property.*;
import java.time.LocalDate;


public class Devoluciones {

    // =====================================================
    // CAMPOS PRINCIPALES (MAPEAN LA TABLA DEVOLUCIONES)
    // =====================================================

    /** ID único de la devolución (PK) */
    private IntegerProperty idDevolucion = new SimpleIntegerProperty();

    /** ID de la venta asociada */
    private IntegerProperty idVenta = new SimpleIntegerProperty();

    /** ID del detalle de venta (producto específico) */
    private IntegerProperty idDetalle = new SimpleIntegerProperty();

    /** ID del producto devuelto */
    private IntegerProperty idProducto = new SimpleIntegerProperty();

    /** Cantidad devuelta del producto */
    private IntegerProperty cantidad = new SimpleIntegerProperty();

    /** Motivo de la devolución */
    private StringProperty motivo = new SimpleStringProperty();

    /** Fecha en la que se realiza la devolución */
    private ObjectProperty<LocalDate> fechaDevolucion = new SimpleObjectProperty<>();

    /** ID del cliente */
    private IntegerProperty idCliente = new SimpleIntegerProperty();

    /** ID del usuario que procesa la devolución */
    private IntegerProperty idUsuario = new SimpleIntegerProperty();

    /** Observaciones adicionales */
    private StringProperty observaciones = new SimpleStringProperty();

    /** ID de la factura asociada (si existe) */
    private IntegerProperty idFactura = new SimpleIntegerProperty();

    /**
     * MONTO DEVUELTO AL CLIENTE
     * Representa el valor monetario de la devolución.
     * Ejemplo: precioUnitario × cantidadDevuelta
     */
    private DoubleProperty monto = new SimpleDoubleProperty();

    // =====================================================
    // CAMPOS ADICIONALES (NO EXISTEN EN LA BD)
    // Usados SOLO para vistas, validaciones y reportes
    // =====================================================

    /** Nombre completo del cliente (para tablas) */
    private StringProperty nombreCliente = new SimpleStringProperty();

    /** Nombre del producto devuelto */
    private StringProperty nombreProducto = new SimpleStringProperty();

    /** Nombre del usuario que realizó la devolución */
    private StringProperty nombreUsuario = new SimpleStringProperty();

    /** Cantidad vendida originalmente (para validación) */
    private IntegerProperty cantidadVendida = new SimpleIntegerProperty();

    // =====================================================
    // GETTERS / SETTERS / PROPERTIES
    // =====================================================

    // -------- idDevolucion --------
    public int getIdDevolucion() { return idDevolucion.get(); }
    public void setIdDevolucion(int value) { idDevolucion.set(value); }
    public IntegerProperty idDevolucionProperty() { return idDevolucion; }

    // -------- idVenta --------
    public int getIdVenta() { return idVenta.get(); }
    public void setIdVenta(int value) { idVenta.set(value); }
    public IntegerProperty idVentaProperty() { return idVenta; }

    // -------- idDetalle --------
    public int getIdDetalle() { return idDetalle.get(); }
    public void setIdDetalle(int value) { idDetalle.set(value); }
    public IntegerProperty idDetalleProperty() { return idDetalle; }

    // -------- idProducto --------
    public int getIdProducto() { return idProducto.get(); }
    public void setIdProducto(int value) { idProducto.set(value); }
    public IntegerProperty idProductoProperty() { return idProducto; }

    // -------- cantidad --------
    public int getCantidad() { return cantidad.get(); }
    public void setCantidad(int value) { cantidad.set(value); }
    public IntegerProperty cantidadProperty() { return cantidad; }

    // -------- cantidadVendida (NO BD) --------
    public int getCantidadVendida() { return cantidadVendida.get(); }
    public void setCantidadVendida(int value) { cantidadVendida.set(value); }
    public IntegerProperty cantidadVendidaProperty() { return cantidadVendida; }

    // -------- motivo --------
    public String getMotivo() { return motivo.get(); }
    public void setMotivo(String value) { motivo.set(value); }
    public StringProperty motivoProperty() { return motivo; }

    // -------- fechaDevolucion --------
    public LocalDate getFechaDevolucion() { return fechaDevolucion.get(); }
    public void setFechaDevolucion(LocalDate value) { fechaDevolucion.set(value); }
    public ObjectProperty<LocalDate> fechaDevolucionProperty() { return fechaDevolucion; }

    // -------- idCliente --------
    public int getIdCliente() { return idCliente.get(); }
    public void setIdCliente(int value) { idCliente.set(value); }
    public IntegerProperty idClienteProperty() { return idCliente; }

    // -------- idUsuario --------
    public int getIdUsuario() { return idUsuario.get(); }
    public void setIdUsuario(int value) { idUsuario.set(value); }
    public IntegerProperty idUsuarioProperty() { return idUsuario; }

    // -------- observaciones --------
    public String getObservaciones() { return observaciones.get(); }
    public void setObservaciones(String value) { observaciones.set(value); }
    public StringProperty observacionesProperty() { return observaciones; }

    // -------- idFactura --------
    public int getIdFactura() { return idFactura.get(); }
    public void setIdFactura(int value) { idFactura.set(value); }
    public IntegerProperty idFacturaProperty() { return idFactura; }

    // -------- monto --------
    public double getMonto() { return monto.get(); }
    public void setMonto(double value) { monto.set(value); }
    public DoubleProperty montoProperty() { return monto; }

    // =====================================================
    // CAMPOS VISUALES (TABLAS / REPORTES)
    // =====================================================

    // -------- nombreCliente --------
    public String getNombreCliente() { return nombreCliente.get(); }
    public void setNombreCliente(String value) { nombreCliente.set(value); }
    public StringProperty nombreClienteProperty() { return nombreCliente; }

    // -------- nombreProducto --------
    public String getNombreProducto() { return nombreProducto.get(); }
    public void setNombreProducto(String value) { nombreProducto.set(value); }
    public StringProperty nombreProductoProperty() { return nombreProducto; }

    // -------- nombreUsuario --------
    public String getNombreUsuario() { return nombreUsuario.get(); }
    public void setNombreUsuario(String value) { nombreUsuario.set(value); }
    public StringProperty nombreUsuarioProperty() { return nombreUsuario; }
}

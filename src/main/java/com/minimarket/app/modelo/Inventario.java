package com.minimarket.app.modelo;

import javafx.beans.property.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Inventario {

    private final IntegerProperty idProducto = new SimpleIntegerProperty();
    private final StringProperty nombre = new SimpleStringProperty();
    private final StringProperty descripcion = new SimpleStringProperty();
    private final IntegerProperty cantidad = new SimpleIntegerProperty();
    private final ObjectProperty<BigDecimal> precio = new SimpleObjectProperty<>();
    private final StringProperty proveedor = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> fechaIngreso = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> fechaVencimiento = new SimpleObjectProperty<>();

    public Inventario() {}

    public Inventario(int idProducto, String nombre, String descripcion, int cantidad,
                      BigDecimal precio, String proveedor,
                      LocalDateTime fechaIngreso, LocalDate fechaVencimiento) {
        this.idProducto.set(idProducto);
        this.nombre.set(nombre);
        this.descripcion.set(descripcion);
        this.cantidad.set(cantidad);
        this.precio.set(precio);
        this.proveedor.set(proveedor);
        this.fechaIngreso.set(fechaIngreso);
        this.fechaVencimiento.set(fechaVencimiento);
    }

    // Getters y setters con propiedades

    public int getIdProducto() {
        return idProducto.get();
    }

    public void setIdProducto(int idProducto) {
        this.idProducto.set(idProducto);
    }

    public IntegerProperty idProductoProperty() {
        return idProducto;
    }

    public String getNombre() {
        return nombre.get();
    }

    public void setNombre(String nombre) {
        this.nombre.set(nombre);
    }

    public StringProperty nombreProperty() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion.get();
    }

    public void setDescripcion(String descripcion) {
        this.descripcion.set(descripcion);
    }

    public StringProperty descripcionProperty() {
        return descripcion;
    }

    public int getCantidad() {
        return cantidad.get();
    }

    public void setCantidad(int cantidad) {
        this.cantidad.set(cantidad);
    }

    public IntegerProperty cantidadProperty() {
        return cantidad;
    }

    public BigDecimal getPrecio() {
        return precio.get();
    }

    public void setPrecio(BigDecimal precio) {
        this.precio.set(precio);
    }

    public ObjectProperty<BigDecimal> precioProperty() {
        return precio;
    }

    public String getProveedor() {
        return proveedor.get();
    }

    public void setProveedor(String proveedor) {
        this.proveedor.set(proveedor);
    }

    public StringProperty proveedorProperty() {
        return proveedor;
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso.get();
    }

    public void setFechaIngreso(LocalDateTime fechaIngreso) {
        this.fechaIngreso.set(fechaIngreso);
    }

    public ObjectProperty<LocalDateTime> fechaIngresoProperty() {
        return fechaIngreso;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento.get();
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento.set(fechaVencimiento);
    }

    public ObjectProperty<LocalDate> fechaVencimientoProperty() {
        return fechaVencimiento;
    }

    // Métodos de negocio

    public void reducirStock(int cantidad) {
        if (cantidad > 0 && this.getCantidad() >= cantidad) {
            this.setCantidad(this.getCantidad() - cantidad);
        }
    }

    public boolean estaVencido() {
        return getFechaVencimiento() != null && getFechaVencimiento().isBefore(LocalDate.now());
    }

    public boolean estaPorVencer(int dias) {
        return getFechaVencimiento() != null &&
                getFechaVencimiento().isBefore(LocalDate.now().plusDays(dias)) &&
                !estaVencido();
    }

    @Override
    public String toString() {
        return "Inventario{" +
                "idProducto=" + getIdProducto() +
                ", nombre='" + getNombre() + '\'' +
                ", descripcion='" + getDescripcion() + '\'' +
                ", cantidad=" + getCantidad() +
                ", precio=" + getPrecio() +
                ", proveedor='" + getProveedor() + '\'' +
                ", fechaIngreso=" + getFechaIngreso() +
                ", fechaVencimiento=" + getFechaVencimiento() +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Inventario)) return false;
        Inventario that = (Inventario) o;
        return getIdProducto() == that.getIdProducto();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(getIdProducto());
    }
}

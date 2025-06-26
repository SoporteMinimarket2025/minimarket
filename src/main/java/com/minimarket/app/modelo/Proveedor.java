package com.minimarket.app.modelo;

import java.time.LocalDate;

public class Proveedor {
    private int id;
    private String nombre;
    private String telefono;
    private String correo;
    private String direccion;
    private String runt;
    private LocalDate fechaRegistro;
    private boolean activo;

    // Constructores
    public Proveedor() {
        this.fechaRegistro = LocalDate.now();
        this.activo = true;
    }

    public Proveedor(int id, String nombre, String telefono, String correo,
                     String direccion, String runt, LocalDate fechaRegistro,
                     boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.runt = runt;
        this.fechaRegistro = fechaRegistro;
        this.activo = activo;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getRunt() {
        return runt;
    }

    public void setRunt(String runt) {
        this.runt = runt;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    // Métodos de negocio
    public void desactivar() {
        this.activo = false;
    }

    public void activar() {
        this.activo = true;
    }

    public boolean estaActivo() {
        return this.activo;
    }

    public boolean tieneCorreoValido() {
        return this.correo != null && this.correo.contains("@");
    }

    @Override
    public String toString() {
        return "Proveedor{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", telefono='" + telefono + '\'' +
                ", correo='" + correo + '\'' +
                ", activo=" + activo +
                '}';
    }
}

package com.minimarket.app.modelo;

public enum Rol {
    ADMIN("Administrador"),
    EMPLEADO("Empleado");

    private final String nombre;

    Rol(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}



package com.minimarket.app.modelo;

import java.time.LocalDate;

public class Usuario {
    private int id;
    private TipoIdentificacion tipoIdentificacion;
    private String identificacion;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;
    private String username;
    private String password;
    private Rol rol;
    private String correo;

    // Constructor vacío
    public Usuario() {}

    // Constructor completo
    public Usuario(int id, TipoIdentificacion tipoIdentificacion, String identificacion, String nombre, String apellido,
                   LocalDate fechaNacimiento, String username, String password, Rol rol, String correo) {
        this.id = id;
        this.tipoIdentificacion = tipoIdentificacion;
        this.identificacion = identificacion;
        this.nombre = nombre;
        this.apellido = apellido;
        this.fechaNacimiento = fechaNacimiento;
        this.username = username;
        this.password = password;
        this.rol = rol;
        this.correo = correo;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public TipoIdentificacion getTipoIdentificacion() { return tipoIdentificacion; }
    public void setTipoIdentificacion(TipoIdentificacion tipoIdentificacion) { this.tipoIdentificacion = tipoIdentificacion; }

    public String getIdentificacion() { return identificacion; }
    public void setIdentificacion(String identificacion) { this.identificacion = identificacion; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    // 👇 Nuevos métodos útiles
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public String getRolLegible() {
        return rol != null ? rol.getNombre() : "";
    }

    public String getTipoIdentificacionLegible() {
        return tipoIdentificacion != null ? tipoIdentificacion.getDescripcion() : "";
    }
}

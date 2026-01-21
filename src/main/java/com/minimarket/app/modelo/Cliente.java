package com.minimarket.app.modelo;

import java.time.LocalDate;

/**
 * ==========================================================
 * MODELO: Cliente
 * ----------------------------------------------------------
 * Representa a un cliente del minimarket, con su información
 * básica de contacto e identificación.
 * ----------------------------------------------------------
 * Esta clase se utiliza junto con:
 *  - ClienteDAO: para operaciones CRUD en base de datos
 *  - Cuenta: para manejar créditos o saldos pendientes
 *  - MovimientoCuenta: para registrar abonos o compras a crédito
 * ==========================================================
 */
public class Cliente {

    /** Identificador único del cliente en la base de datos */
    private int id;

    /** Nombres del cliente */
    private String nombre;

    /** Apellidos del cliente */
    private String apellido;

    /** Tipo de documento (CC, NIT, CE, CF, etc.) */
    private TipoIdentificacion tipoIdentificacion;

    /** Número de documento del cliente */
    private String identificacion;

    /** Teléfono de contacto del cliente */
    private String telefono;

    /** Correo electrónico del cliente */
    private String email;

    /** Fecha en que se registró el cliente en el sistema */
    private LocalDate fechaRegistro;

    /** Estado del cliente: true = activo / false = inactivo */
    private boolean activo;

    // ==========================================================
    // CONSTRUCTORES
    // ==========================================================

    /** Constructor vacío (requerido por JavaFX y DAO) */
    public Cliente() {}

    /**
     * Constructor completo (útil para crear objetos en memoria).
     */
    public Cliente(int id, String nombre, String apellido,
                   TipoIdentificacion tipoIdentificacion,
                   String identificacion, String telefono,
                   String email, LocalDate fechaRegistro, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.tipoIdentificacion = tipoIdentificacion;
        this.identificacion = identificacion;
        this.telefono = telefono;
        this.email = email;
        this.fechaRegistro = fechaRegistro;
        this.activo = activo;
    }

    // ==========================================================
    // GETTERS Y SETTERS
    // ==========================================================

    /** Obtiene el ID único del cliente */
    public int getId() { return id; }

    /** Asigna el ID del cliente */
    public void setId(int id) { this.id = id; }

    /** Obtiene el nombre del cliente */
    public String getNombre() { return nombre; }

    /** Asigna el nombre del cliente */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /** Obtiene el apellido del cliente */
    public String getApellido() { return apellido; }

    /** Asigna el apellido del cliente */
    public void setApellido(String apellido) { this.apellido = apellido; }

    /** Obtiene el tipo de identificación del cliente (CC, NIT, etc.) */
    public TipoIdentificacion getTipoIdentificacion() { return tipoIdentificacion; }

    /** Asigna el tipo de identificación */
    public void setTipoIdentificacion(TipoIdentificacion tipoIdentificacion) { this.tipoIdentificacion = tipoIdentificacion; }

    /** Obtiene el número de identificación */
    public String getIdentificacion() { return identificacion; }

    /** Asigna el número de identificación */
    public void setIdentificacion(String identificacion) { this.identificacion = identificacion; }

    /** Obtiene el número de teléfono del cliente */
    public String getTelefono() { return telefono; }

    /** Asigna el número de teléfono */
    public void setTelefono(String telefono) { this.telefono = telefono; }

    /** Obtiene el correo electrónico */
    public String getEmail() { return email; }

    /** Asigna el correo electrónico */
    public void setEmail(String email) { this.email = email; }

    /** Obtiene la fecha de registro */
    public LocalDate getFechaRegistro() { return fechaRegistro; }

    /** Asigna la fecha de registro */
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    /** Indica si el cliente está activo */
    public boolean isActivo() { return activo; }

    /** Define el estado activo/inactivo del cliente */
    public void setActivo(boolean activo) { this.activo = activo; }

    // ==========================================================
    // MÉTODOS AUXILIARES
    // ==========================================================

    /**
     * Representación textual del cliente.
     * Se usa principalmente para mostrar en ComboBox o ListView.
     * Ejemplo: “Carlos Pérez (12345678)”
     */
    @Override
    public String toString() {
        return nombre + " " + apellido + " (" + identificacion + ")";
    }
}

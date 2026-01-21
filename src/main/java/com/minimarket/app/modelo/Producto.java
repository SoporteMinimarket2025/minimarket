package com.minimarket.app.modelo;

public class Producto {

    private int id;
    private String codigo;         // NUEVO campo código
    private String nombre;
    private String descripcion;
    private double precio;
    private Integer categoriaId;
    private Integer proveedorId;
    private boolean activo;

    // Nombres descriptivos para mostrar en la vista (no se guardan en BD)
    private String categoriaNombre;
    private String proveedorNombre;

    public Producto() {
        this.activo = true;
    }

    public Producto(int id, String codigo, String nombre, String descripcion, double precio,
                    Integer categoriaId, Integer proveedorId, boolean activo) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.categoriaId = categoriaId;
        this.proveedorId = proveedorId;
        this.activo = activo;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public Integer getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Integer categoriaId) { this.categoriaId = categoriaId; }

    public Integer getProveedorId() { return proveedorId; }
    public void setProveedorId(Integer proveedorId) { this.proveedorId = proveedorId; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public String getProveedorNombre() { return proveedorNombre; }
    public void setProveedorNombre(String proveedorNombre) { this.proveedorNombre = proveedorNombre; }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + proveedorNombre + ") $" + precio;
    }
}

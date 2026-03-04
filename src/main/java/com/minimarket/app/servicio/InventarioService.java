package com.minimarket.app.servicio;
import java.util.ArrayList;
import java.util.List;

public class InventarioService {

    private List<String> productos = new ArrayList<>();

    public void registrarProducto(String nombre) {
        productos.add(nombre);
    }

    public List<String> obtenerProductos() {
        return productos;
    }
}

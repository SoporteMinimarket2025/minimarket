package com.minimarket.app.controlador;

import com.minimarket.app.dao.VentaDAO;
import com.minimarket.app.modelo.Venta;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VentaController {
    private final VentaDAO ventaDAO;

    public VentaController() {
        this.ventaDAO = new VentaDAO();
    }

    public Venta registrarVenta(BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El total debe ser mayor que cero");
        }

        Venta nuevaVenta = new Venta();
        nuevaVenta.setFecha(LocalDateTime.now());
        nuevaVenta.setTotal(total);

        int idGenerado = ventaDAO.insertarVenta(nuevaVenta);

        if (idGenerado == -1) {
            throw new IllegalStateException("No se pudo registrar la venta");
        }

        return nuevaVenta; // Ya tiene el ID actualizado por el DAO
    }

    // Resto de métodos...
}
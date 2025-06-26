package com.minimarket.app.controlador;

import com.minimarket.app.dao.DevolucionesDAO;
import com.minimarket.app.modelo.Devoluciones;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

public class DevolucionesController {
    private final DevolucionesDAO devolucionesDAO;
    private static final List<String> ESTADOS_VALIDOS = List.of("PENDIENTE", "APROBADA", "RECHAZADA", "COMPLETADA");

    public DevolucionesController(DevolucionesDAO devolucionesDAO) {
        this.devolucionesDAO = Objects.requireNonNull(devolucionesDAO,
                "El DAO de devoluciones no puede ser nulo");
    }

    // Métodos de validación
    private void validarId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser un número positivo");
        }
    }

    private void validarEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado.toUpperCase())) {
            throw new IllegalArgumentException("Estado no válido. Los estados permitidos son: " + ESTADOS_VALIDOS);
        }
    }

    private void validarDevolucion(Devoluciones devolucion) {
        if (devolucion == null) {
            throw new IllegalArgumentException("La devolución no puede ser nula");
        }
        if (devolucion.getVentaId() <= 0) {
            throw new IllegalArgumentException("El ID de venta debe ser positivo");
        }
        if (devolucion.getProductoId() <= 0) {
            throw new IllegalArgumentException("El ID de producto debe ser positivo");
        }
        if (devolucion.getCantidad() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser positiva");
        }
        if (devolucion.getMotivo() == null || devolucion.getMotivo().isBlank()) {
            throw new IllegalArgumentException("El motivo no puede estar vacío");
        }
        if (devolucion.getFechaDevolucion() == null) {
            throw new IllegalArgumentException("La fecha de devolución no puede ser nula");
        }
        validarEstado(devolucion.getEstado());
        if (devolucion.getMontoReembolso() == null || devolucion.getMontoReembolso().signum() < 0) {
            throw new IllegalArgumentException("El monto de reembolso debe ser positivo");
        }
    }

    // Resto de los métodos del controlador...
    public Optional<Devoluciones> obtenerDevolucionPorId(int id) {
        validarId(id); // Ahora este método existe
        try {
            return devolucionesDAO.obtenerPorId(id);
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener devolución con ID: " + id, e);
        }
    }

    // ... (otros métodos que usan estas validaciones)
}
package com.minimarket.app.controlador;

import com.minimarket.app.dao.*;
import com.minimarket.app.modelo.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class DevolucionesController {

    private final DevolucionesDAO devolucionesDAO;
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();
    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MovimientoCuentaDAO movimientoCuentaDAO = new MovimientoCuentaDAO();

    private static final List<String> ESTADOS_VALIDOS = List.of("PENDIENTE", "APROBADA", "RECHAZADA", "COMPLETADA");

    public DevolucionesController(DevolucionesDAO devolucionesDAO) {
        this.devolucionesDAO = Objects.requireNonNull(devolucionesDAO, "El DAO de devoluciones no puede ser nulo");
    }

    // ==============================
    // Validaciones internas
    // ==============================
    private void validarId(int id) {
        if (id <= 0) throw new IllegalArgumentException("El ID debe ser un número positivo.");
    }

    private void validarEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado.toUpperCase())) {
            throw new IllegalArgumentException("Estado no válido. Los permitidos son: " + ESTADOS_VALIDOS);
        }
    }

    private void validarDevolucion(Devoluciones devolucion) {
        if (devolucion == null) throw new IllegalArgumentException("La devolución no puede ser nula.");
        if (devolucion.getVentaId() <= 0) throw new IllegalArgumentException("ID de venta inválido.");
        if (devolucion.getProductoId() <= 0) throw new IllegalArgumentException("ID de producto inválido.");
        if (devolucion.getCantidad() <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva.");
        if (devolucion.getMotivo() == null || devolucion.getMotivo().isBlank())
            throw new IllegalArgumentException("El motivo no puede estar vacío.");
        if (devolucion.getFechaDevolucion() == null)
            throw new IllegalArgumentException("La fecha de devolución no puede ser nula.");
        validarEstado(devolucion.getEstado());
        if (devolucion.getMontoReembolso() == null || devolucion.getMontoReembolso().signum() < 0)
            throw new IllegalArgumentException("El monto de reembolso debe ser positivo.");
    }

    // ==============================
    // CRUD
    // ==============================
    public boolean registrarDevolucion(Devoluciones devolucion) {
        validarDevolucion(devolucion);
        try {
            boolean registrada = devolucionesDAO.insertar(devolucion);

            if (registrada && (devolucion.getEstado().equalsIgnoreCase("APROBADA") || devolucion.getEstado().equalsIgnoreCase("COMPLETADA"))) {
                productoDAO.sumarStock(devolucion.getProductoId(), devolucion.getCantidad());
            }

            return registrada;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar devolución", e);
        }
    }

    public boolean actualizarDevolucion(Devoluciones devolucion) {
        validarId(devolucion.getId());
        validarDevolucion(devolucion);

        try {
            Optional<Devoluciones> devolucionAnteriorOpt = devolucionesDAO.obtenerPorId(devolucion.getId());
            if (devolucionAnteriorOpt.isEmpty()) throw new RuntimeException("No existe devolución previa");

            String estadoAnterior = devolucionAnteriorOpt.get().getEstado();

            boolean actualizada = devolucionesDAO.actualizar(devolucion);

            if (actualizada) {
                if (!estadoAnterior.equalsIgnoreCase(devolucion.getEstado())
                        && (devolucion.getEstado().equalsIgnoreCase("APROBADA") || devolucion.getEstado().equalsIgnoreCase("COMPLETADA"))) {
                    productoDAO.sumarStock(devolucion.getProductoId(), devolucion.getCantidad());
                }
            }

            return actualizada;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar devolución", e);
        }
    }

    public boolean eliminarDevolucion(int id) {
        validarId(id);
        try {
            return devolucionesDAO.eliminar(id);
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar devolución", e);
        }
    }

    public Optional<Devoluciones> obtenerDevolucionPorId(int id) {
        validarId(id);
        try {
            return devolucionesDAO.obtenerPorId(id);
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener devolución con ID: " + id, e);
        }
    }

    public List<Devoluciones> obtenerTodas() {
        try {
            return devolucionesDAO.obtenerTodas();
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener devoluciones", e);
        }
    }

    public List<String> obtenerEstadosValidos() {
        return ESTADOS_VALIDOS;
    }

    // ==============================
    // Búsquedas adicionales
    // ==============================
    public List<Devoluciones> obtenerDevolucionesPorFactura(int ventaId) {
        try {
            return devolucionesDAO.obtenerPorNumeroFactura(ventaId);
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener devoluciones por factura", e);
        }
    }

    public List<Devoluciones> obtenerDevolucionesPorCedula(String cedula) {
        try {
            return devolucionesDAO.obtenerPorCedulaCliente(cedula);
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener devoluciones por cédula", e);
        }
    }

    // ==============================
    // Procesar devolución COMPLETA (stock + crédito)
    // ==============================
    public boolean procesarDevolucion(int devolucionId) {
        try {
            Optional<Devoluciones> devolucionOpt = devolucionesDAO.obtenerPorId(devolucionId);
            if (devolucionOpt.isEmpty()) return false;
            Devoluciones devolucion = devolucionOpt.get();

            // 1️⃣ Sumar stock
            productoDAO.sumarStock(devolucion.getProductoId(), devolucion.getCantidad());

            // 2️⃣ Reembolso a cuenta (si la venta fue a crédito)
            Venta venta = ventaDAO.obtenerVentaPorId(devolucion.getVentaId());
            if (venta != null && venta.getFormaPago() == FormaPago.CREDITO && venta.getClienteId() != null) {
                Cuenta cuenta = cuentaDAO.obtenerCuentaPorClienteId(venta.getClienteId());
                if (cuenta != null) {
                    BigDecimal nuevoSaldo = cuenta.getSaldo().subtract(devolucion.getMontoReembolso());
                    cuentaDAO.actualizarSaldo(cuenta.getIdCuenta(), nuevoSaldo);

                    MovimientoCuenta movimiento = new MovimientoCuenta();
                    movimiento.setCuentaId(cuenta.getIdCuenta());
                    movimiento.setTipo(TipoMovimiento.DEVOLUCION);
                    movimiento.setMonto(devolucion.getMontoReembolso());
                    movimiento.setFecha(LocalDateTime.now());
                    movimiento.setObservacion("Devolución ID " + devolucion.getId());
                    movimientoCuentaDAO.registrarMovimiento(movimiento);
                }
            }

            // 3️⃣ Actualizar estado a COMPLETADA
            devolucion.setEstado("COMPLETADA");
            devolucionesDAO.actualizar(devolucion);

            return true;
        } catch (Exception e) {
            System.err.println("❌ Error al procesar devolución: " + e.getMessage());
            return false;
        }
    }
}

package com.minimarket.app.controlador;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.dao.*;
import com.minimarket.app.modelo.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class FacturaController {

    private final FacturaDAO facturaDAO;
    private final CuentaDAO cuentaDAO;
    private final MovimientoCuentaDAO movimientoDAO;
    private final ClienteDAO clienteDAO;

    // Constructor inicializa los DAOs necesarios
    public FacturaController() {
        this.facturaDAO = new FacturaDAO();
        this.cuentaDAO = new CuentaDAO();
        this.movimientoDAO = new MovimientoCuentaDAO();
        this.clienteDAO = new ClienteDAO();
    }

    // Listar todas las facturas
    public List<Factura> listarFacturas() throws SQLException {
        return facturaDAO.obtenerTodas();
    }

    /**
     * Registra una factura y si es tipo CREDITO, procesa la venta a crédito.
     * Todo dentro de una transacción para asegurar consistencia.
     *
     * @param factura           Factura a registrar
     * @param identificacionCliente Identificación del cliente para ventas a crédito
     * @return true si se guardó correctamente
     * @throws SQLException en caso de error
     */
    public boolean registrarFactura(Factura factura, String identificacionCliente) throws SQLException {
        // Validaciones básicas: factura no nula, total > 0, campos obligatorios
        if (factura == null
                || factura.getTotal() == null
                || factura.getTotal().compareTo(BigDecimal.ZERO) <= 0  // total > 0
                || identificacionCliente == null
                || factura.getTipo() == null
                || factura.getFecha() == null) {
            throw new IllegalArgumentException("Datos incompletos o inválidos en la factura.");
        }

        try (Connection conn = ConexionDB.obtenerConexion()) {
            conn.setAutoCommit(false); // Inicia la transacción

            boolean guardado = facturaDAO.guardar(factura, conn);

            if (!guardado) {
                conn.rollback(); // Rollback si falla guardar factura
                throw new SQLException("No se pudo guardar la factura.");
            }

            // Si es venta a crédito, procesar cuenta y movimiento
            if (factura.getTipo() == TipoFactura.CREDITO) {
                procesarVentaCredito(factura, identificacionCliente, conn);
            }

            conn.commit(); // Confirmar transacción
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Error al registrar factura: " + e.getMessage());
            throw e; // Propagar para control externo
        }
    }

    /**
     * Procesa venta a crédito: crea o actualiza cuenta y registra movimiento.
     * Se asume que la conexión está abierta y autoCommit está desactivado.
     *
     * @param factura           Factura registrada
     * @param identificacionCliente Identificación cliente
     * @param conn              Conexión abierta SQL
     * @throws SQLException en caso de error
     */
    private void procesarVentaCredito(Factura factura, String identificacionCliente, Connection conn) throws SQLException {
        // Buscar cliente por identificación
        Cliente cliente = clienteDAO.obtenerPorIdentificacion(identificacionCliente, conn);
        if (cliente == null) {
            throw new SQLException("Cliente no encontrado con identificación: " + identificacionCliente);
        }

        // Obtener cuenta existente o crear nueva
        Cuenta cuenta = cuentaDAO.obtenerCuentaPorClienteId(cliente.getId(), conn);
        BigDecimal totalFactura = factura.getTotal();

        if (cuenta == null) {
            // Crear cuenta nueva con saldo igual a total factura
            cuenta = new Cuenta();
            cuenta.setClienteId(cliente.getId());
            cuenta.setSaldo(totalFactura);
            cuenta.setPermitidoCredito(true);
            cuenta.setFechaActualizacion(LocalDateTime.now());

            boolean creado = cuentaDAO.crearCuenta(cuenta, conn);
            if (!creado) {
                throw new SQLException("No se pudo crear la cuenta para el cliente: " + identificacionCliente);
            }
        } else {
            // Actualizar saldo sumando total factura
            BigDecimal nuevoSaldo = cuenta.getSaldo().add(totalFactura);
            boolean actualizado = cuentaDAO.actualizarSaldo(cuenta.getIdCuenta(), nuevoSaldo, conn);
            if (!actualizado) {
                throw new SQLException("No se pudo actualizar el saldo de la cuenta para el cliente: " + identificacionCliente);
            }
            cuenta.setSaldo(nuevoSaldo);
            cuenta.setFechaActualizacion(LocalDateTime.now());
        }

        // Registrar movimiento crédito en cuenta
        MovimientoCuenta movimiento = new MovimientoCuenta();
        movimiento.setCuentaId(cuenta.getIdCuenta());
        movimiento.setTipo(TipoMovimiento.CREDITO);
        movimiento.setMonto(totalFactura);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setObservacion("Venta a crédito - Factura #" + factura.getIdFactura());

        boolean movimientoRegistrado = movimientoDAO.registrarMovimiento(movimiento, conn);
        if (!movimientoRegistrado) {
            throw new SQLException("No se pudo registrar movimiento de crédito para la cuenta: " + cuenta.getIdCuenta());
        }

        System.out.println("✅ Venta a crédito procesada correctamente para el cliente: " + identificacionCliente);
    }

    // Eliminar factura (asegúrate que exista método eliminar en FacturaDAO)
    public boolean eliminarFactura(int idFactura) throws SQLException {
        return facturaDAO.eliminar(idFactura);
    }

    // Buscar factura por ID
    public Factura buscarFacturaPorId(int id) throws SQLException {
        return facturaDAO.buscarPorId(id);
    }

    // Filtrar facturas por tipo
    public List<Factura> filtrarPorTipo(TipoFactura tipo) throws SQLException {
        return facturaDAO.obtenerTodas().stream()
                .filter(f -> f.getTipo() == tipo)
                .collect(Collectors.toList());
    }

    // Filtrar facturas por rango de fecha usando Timestamp convertido a LocalDate
    public List<Factura> filtrarPorFecha(Timestamp desde, Timestamp hasta) throws SQLException {
        LocalDate desdeLocalDate = desde.toLocalDateTime().toLocalDate();
        LocalDate hastaLocalDate = hasta.toLocalDateTime().toLocalDate();

        return facturaDAO.obtenerTodas().stream()
                .filter(f -> {
                    LocalDate fechaFactura = f.getFecha();
                    // Compara si fechaFactura está dentro del rango [desde, hasta]
                    return (fechaFactura.isEqual(desdeLocalDate) || fechaFactura.isAfter(desdeLocalDate)) &&
                            (fechaFactura.isEqual(hastaLocalDate) || fechaFactura.isBefore(hastaLocalDate));
                })
                .collect(Collectors.toList());
    }
}

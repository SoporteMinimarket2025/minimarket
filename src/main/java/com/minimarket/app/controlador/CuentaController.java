package com.minimarket.app.controlador;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.dao.CuentaDAO;
import com.minimarket.app.dao.MovimientoCuentaDAO;
import com.minimarket.app.modelo.Cuenta;
import com.minimarket.app.modelo.MovimientoCuenta;
import com.minimarket.app.modelo.TipoMovimiento;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;

public class CuentaController {

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MovimientoCuentaDAO movimientoDAO = new MovimientoCuentaDAO();

    // -------------------------------------------------------------
    // 1. Obtener cuenta por ID del cliente
    // -------------------------------------------------------------
    public Cuenta obtenerCuentaPorCliente(int clienteId) {
        return cuentaDAO.obtenerCuentaPorClienteId(clienteId);
    }

    // -------------------------------------------------------------
    // 2. Obtener cuenta por identificación (Cédula, DNI, CC)
    // -------------------------------------------------------------
    public Cuenta obtenerCuentaPorIdentificacion(String identificacion) {
        try {
            return cuentaDAO.obtenerCuentaPorIdentificacionCliente(identificacion);
        } catch (Exception e) {
            System.err.println("Error al obtener cuenta por identificación: " + e.getMessage());
            return null;
        }
    }

    // -------------------------------------------------------------
    // 3. Registrar movimiento + actualizar saldo (Transacción segura)
    // -------------------------------------------------------------
    public boolean registrarMovimiento(Cuenta cuenta, String tipo, BigDecimal monto, String observacion) {

        if (cuenta == null || tipo == null || monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Datos inválidos para registrar el movimiento.");
            return false;
        }

        tipo = tipo.toUpperCase();
        if (!tipo.equals("ABONO") && !tipo.equals("CREDITO")) {
            System.out.println("Tipo de movimiento no válido: " + tipo);
            return false;
        }

        // Validar abonos
        if (tipo.equals("ABONO") && cuenta.getSaldo().compareTo(monto) < 0) {
            System.out.println("Saldo insuficiente para realizar el abono.");
            return false;
        }

        try (Connection conn = ConexionDB.obtenerConexion()) {

            conn.setAutoCommit(false); // iniciamos transacción

            // Crear objeto movimiento
            MovimientoCuenta mov = new MovimientoCuenta();
            mov.setCuentaId(cuenta.getIdCuenta());
            mov.setTipo(TipoMovimiento.valueOf(tipo));
            mov.setMonto(monto);
            mov.setFecha(LocalDateTime.now());
            mov.setObservacion(observacion);

            // Registrar movimiento con la misma conexión
            boolean exito = movimientoDAO.registrarMovimiento(mov, conn);
            if (!exito) {
                conn.rollback();
                System.out.println("Error al registrar movimiento.");
                return false;
            }

            // Calcular nuevo saldo
            BigDecimal nuevoSaldo = tipo.equals("ABONO")
                    ? cuenta.getSaldo().subtract(monto)
                    : cuenta.getSaldo().add(monto);

            // Actualizar saldo
            boolean actualizado = cuentaDAO.actualizarSaldo(cuenta.getIdCuenta(), nuevoSaldo, conn);
            if (!actualizado) {
                conn.rollback();
                System.out.println("Error al actualizar saldo.");
                return false;
            }

            conn.commit(); // ÉXITO
            cuenta.setSaldo(nuevoSaldo);

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // -------------------------------------------------------------
    // 4. Obtener lista de movimientos por cuenta
    // -------------------------------------------------------------
    public List<MovimientoCuenta> obtenerMovimientos(int cuentaId) {
        return movimientoDAO.obtenerMovimientosPorCuenta(cuentaId);
    }
}

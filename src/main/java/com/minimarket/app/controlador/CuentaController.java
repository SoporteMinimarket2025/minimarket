package com.minimarket.app.controlador;

import com.minimarket.app.dao.CuentaDAO;
import com.minimarket.app.dao.MovimientoCuentaDAO;
import com.minimarket.app.modelo.Cuenta;
import com.minimarket.app.modelo.MovimientoCuenta;
import com.minimarket.app.modelo.TipoMovimiento;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CuentaController {

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MovimientoCuentaDAO movimientoDAO = new MovimientoCuentaDAO();

    // Buscar cuenta por ID del cliente
    public Cuenta obtenerCuentaPorCliente(int clienteId) {
        return cuentaDAO.obtenerCuentaPorClienteId(clienteId);
    }

    // Buscar cuenta por identificación del cliente (ej: cédula)
    public Cuenta obtenerCuentaPorIdentificacion(String identificacion) {
        return cuentaDAO.obtenerCuentaPorIdentificacionCliente(identificacion);
    }

    // Registrar movimiento (ABONO o COMPRA) y actualizar saldo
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

        // Si es abono, verificar que la cuenta tenga saldo suficiente
        if (tipo.equals("ABONO") && cuenta.getSaldo().compareTo(monto) < 0) {
            System.out.println("Saldo insuficiente para realizar el abono.");
            return false;
        }

        MovimientoCuenta mov = new MovimientoCuenta();
        mov.setCuentaId(cuenta.getIdCuenta());
        mov.setTipo(TipoMovimiento.valueOf(tipo));
        mov.setMonto(monto);
        mov.setFecha(LocalDateTime.now());
        mov.setObservacion(observacion);

        boolean exito = movimientoDAO.registrarMovimiento(mov);
        if (exito) {
            BigDecimal nuevoSaldo = tipo.equals("ABONO")
                    ? cuenta.getSaldo().subtract(monto)
                    : cuenta.getSaldo().add(monto);

            boolean saldoActualizado = cuentaDAO.actualizarSaldo(cuenta.getIdCuenta(), nuevoSaldo);
            if (saldoActualizado) {
                cuenta.setSaldo(nuevoSaldo); // Actualizar objeto en memoria
                return true;
            } else {
                System.out.println("Error al actualizar el saldo.");
            }
        }

        return false;
    }

    // Obtener historial de movimientos de una cuenta
    public List<MovimientoCuenta> obtenerMovimientos(int cuentaId) {
        return movimientoDAO.obtenerMovimientosPorCuenta(cuentaId);
    }
}

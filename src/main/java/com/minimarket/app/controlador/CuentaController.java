package com.minimarket.app.controlador;

import com.minimarket.app.dao.CuentaDAO;
import com.minimarket.app.modelo.Cuenta;
import java.math.BigDecimal;
import java.util.List;

public class CuentaController {
    private final CuentaDAO cuentaDAO;

    public CuentaController() {
        this.cuentaDAO = new CuentaDAO();
    }

    /**
     * Obtiene todas las cuentas del sistema
     * @return Lista de cuentas
     */
    public List<Cuenta> obtenerTodasLasCuentas() {
        return cuentaDAO.obtenerTodasLasCuentas();
    }

    /**
     * Obtiene una cuenta específica por su ID
     * @param idCuenta ID de la cuenta a buscar
     * @return La cuenta encontrada o null si no existe
     */
    public Cuenta obtenerCuentaPorId(int idCuenta) {
        return cuentaDAO.obtenerCuentaPorId(idCuenta);
    }

    /**
     * Crea una nueva cuenta en el sistema
     * @param nombreTitular Nombre del titular de la cuenta
     * @param saldoInicial Saldo inicial de la cuenta
     * @return true si la operación fue exitosa, false en caso contrario
     */
    public boolean crearCuenta(String nombreTitular, BigDecimal saldoInicial) {
        if (nombreTitular == null || nombreTitular.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del titular no puede estar vacío");
        }

        if (saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El saldo inicial no puede ser negativo");
        }

        Cuenta nuevaCuenta = new Cuenta();
        nuevaCuenta.setNombreTitular(nombreTitular);
        nuevaCuenta.setSaldo(saldoInicial);

        return cuentaDAO.insertarCuenta(nuevaCuenta);
    }

    /**
     * Actualiza los datos de una cuenta existente
     * @param idCuenta ID de la cuenta a actualizar
     * @param nuevoNombre Nuevo nombre del titular
     * @param nuevoSaldo Nuevo saldo de la cuenta
     * @return true si la operación fue exitosa, false en caso contrario
     */
    public boolean actualizarCuenta(int idCuenta, String nuevoNombre, BigDecimal nuevoSaldo) {
        Cuenta cuenta = cuentaDAO.obtenerCuentaPorId(idCuenta);
        if (cuenta == null) {
            throw new IllegalArgumentException("La cuenta no existe");
        }

        if (nuevoNombre != null && !nuevoNombre.trim().isEmpty()) {
            cuenta.setNombreTitular(nuevoNombre);
        }

        if (nuevoSaldo != null && nuevoSaldo.compareTo(BigDecimal.ZERO) >= 0) {
            cuenta.setSaldo(nuevoSaldo);
        }

        return cuentaDAO.actualizarCuenta(cuenta);
    }

    /**
     * Realiza un abono a una cuenta
     * @param idCuenta ID de la cuenta a abonar
     * @param monto Monto a abonar
     * @return true si la operación fue exitosa, false en caso contrario
     */
    public boolean abonarACuenta(int idCuenta, BigDecimal monto) {
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto a abonar debe ser positivo");
        }

        Cuenta cuenta = cuentaDAO.obtenerCuentaPorId(idCuenta);
        if (cuenta == null) {
            throw new IllegalArgumentException("La cuenta no existe");
        }

        cuenta.abonar(monto);
        return cuentaDAO.actualizarCuenta(cuenta);
    }

    /**
     * Elimina una cuenta del sistema
     * @param idCuenta ID de la cuenta a eliminar
     * @return true si la operación fue exitosa, false en caso contrario
     */
    public boolean eliminarCuenta(int idCuenta) {
        return cuentaDAO.eliminarCuenta(idCuenta);
    }

    /**
     * Obtiene el saldo actual de una cuenta
     * @param idCuenta ID de la cuenta
     * @return Saldo actual de la cuenta
     */
    public BigDecimal consultarSaldo(int idCuenta) {
        Cuenta cuenta = cuentaDAO.obtenerCuentaPorId(idCuenta);
        if (cuenta == null) {
            throw new IllegalArgumentException("La cuenta no existe");
        }
        return cuenta.getSaldo();
    }
}
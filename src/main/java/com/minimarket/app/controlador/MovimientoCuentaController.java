package com.minimarket.app.controlador;

import com.minimarket.app.dao.MovimientoCuentaDAO;
import com.minimarket.app.modelo.MovimientoCuenta;

import java.util.List;

public class MovimientoCuentaController {

    private final MovimientoCuentaDAO dao = new MovimientoCuentaDAO();

    public List<MovimientoCuenta> obtenerPorCuentaId(int cuentaId) {
        return dao.obtenerMovimientosPorCuenta(cuentaId);
    }

    public boolean eliminarMovimiento(int idMovimiento) {
        return dao.eliminarMovimiento(idMovimiento);
    }

    public boolean registrarMovimiento(MovimientoCuenta movimiento) {
        return dao.registrarMovimiento(movimiento);
    }

    // Podrías agregar métodos como filtrarPorTipo, obtenerUltimosMovimientos, etc.
}


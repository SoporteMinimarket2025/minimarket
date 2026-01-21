package com.minimarket.app.controlador;

import com.minimarket.app.dao.MovimientoCuentaDAO;
import com.minimarket.app.modelo.MovimientoCuenta;
import java.util.List;

/**
 * Controlador lógico que sirve como puente entre la vista y el DAO.
 *
 * Su función principal es recibir peticiones de la vista (por ejemplo, registrar o eliminar un movimiento)
 * y delegar la lógica de acceso a datos al DAO (MovimientoCuentaDAO).
 */
public class MovimientoCuentaController {

    // Instancia del DAO que maneja las operaciones con la base de datos
    private final MovimientoCuentaDAO dao = new MovimientoCuentaDAO();

    /**
     * Obtiene todos los movimientos asociados a una cuenta específica.
     *
     * @param cuentaId ID de la cuenta (cliente) a consultar.
     * @return Lista de movimientos de esa cuenta.
     */
    public List<MovimientoCuenta> obtenerPorCuentaId(int cuentaId) {
        return dao.obtenerMovimientosPorCuenta(cuentaId);
    }

    /**
     * Elimina un movimiento según su ID.
     *
     * @param idMovimiento ID del movimiento a eliminar.
     * @return true si se eliminó correctamente, false si hubo error.
     */
    public boolean eliminarMovimiento(int idMovimiento) {
        return dao.eliminarMovimiento(idMovimiento);
    }

    /**
     * Registra un nuevo movimiento en la base de datos.
     *
     * @param movimiento Objeto MovimientoCuenta con los datos del registro.
     * @return true si se registró exitosamente, false si hubo error.
     */
    public boolean registrarMovimiento(MovimientoCuenta movimiento) {
        return dao.registrarMovimiento(movimiento);
    }

    // 🔧 Se podrían agregar más métodos como:
    // - filtrarPorTipo()
    // - obtenerUltimosMovimientos()
    // - obtenerSaldoPorCuenta()
}

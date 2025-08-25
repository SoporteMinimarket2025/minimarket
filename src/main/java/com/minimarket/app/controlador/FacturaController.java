package com.minimarket.app.controlador;

import com.minimarket.app.dao.CuentaDAO;
import com.minimarket.app.dao.FacturaDAO;
import com.minimarket.app.dao.MovimientoCuentaDAO;
import com.minimarket.app.modelo.Cuenta;
import com.minimarket.app.modelo.Factura;
import com.minimarket.app.modelo.MovimientoCuenta;
import com.minimarket.app.modelo.TipoFactura;
import com.minimarket.app.modelo.TipoMovimiento; // 👈 asegúrate de tener este import arriba


import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class FacturaController {

    private final FacturaDAO facturaDAO;
    private final CuentaDAO cuentaDAO;
    private final MovimientoCuentaDAO movimientoDAO;

    public FacturaController() {
        this.facturaDAO = new FacturaDAO();
        this.cuentaDAO = new CuentaDAO();
        this.movimientoDAO = new MovimientoCuentaDAO();
    }

    public List<Factura> listarFacturas() throws SQLException {
        return facturaDAO.obtenerTodas();
    }

    public boolean registrarFactura(Factura factura) throws SQLException {
        if (factura == null ||
                factura.getTotal() <= 0 ||
                factura.getIdCliente() <= 0 ||
                factura.getTipo() == null ||
                factura.getFecha() == null) {
            throw new IllegalArgumentException("Datos incompletos o inválidos en la factura.");
        }

        boolean guardado = facturaDAO.guardar(factura);

        // Si se guardó y es una venta a crédito, actualizamos cuenta
        if (guardado && factura.getTipo() == TipoFactura.CREDITO) {
            procesarVentaCredito(factura);
        }

        return guardado;
    }

    public boolean eliminarFactura(int idFactura) throws SQLException {
        return facturaDAO.eliminar(idFactura);
    }

    public Factura buscarFacturaPorId(int id) throws SQLException {
        return facturaDAO.buscarPorId(id);
    }

    public List<Factura> filtrarPorTipo(TipoFactura tipo) throws SQLException {
        return facturaDAO.obtenerTodas().stream()
                .filter(f -> f.getTipo() == tipo)
                .collect(Collectors.toList());
    }

    public List<Factura> filtrarPorFecha(Date desde, Date hasta) throws SQLException {
        return facturaDAO.obtenerTodas().stream()
                .filter(f -> !f.getFecha().before(desde) && !f.getFecha().after(hasta))
                .collect(Collectors.toList());
    }

    // 👉 Este método actualiza cuenta y agrega movimiento si es venta a crédito
    private void procesarVentaCredito(Factura factura) {
        int clienteId = factura.getIdCliente();
        BigDecimal total = BigDecimal.valueOf(factura.getTotal());

        Cuenta cuenta = cuentaDAO.obtenerCuentaPorClienteId(clienteId);

        if (cuenta == null) {
            cuenta = new Cuenta();
            cuenta.setClienteId(clienteId);
            cuenta.setSaldo(total);
            cuenta.setFechaActualizacion(LocalDateTime.now());
            cuentaDAO.crearCuenta(cuenta);

            // volver a obtener para tener el idCuenta generado
            cuenta = cuentaDAO.obtenerCuentaPorClienteId(clienteId);
        } else {
            BigDecimal nuevoSaldo = cuenta.getSaldo().add(total);
            cuentaDAO.actualizarSaldo(cuenta.getIdCuenta(), nuevoSaldo);
        }

        MovimientoCuenta movimiento = new MovimientoCuenta();
        movimiento.setCuentaId(cuenta.getIdCuenta());
        movimiento.setTipo(TipoMovimiento.COMPRA); // ✅ Enum, no String
        movimiento.setMonto(total);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setObservacion("Compra a crédito - Factura #" + factura.getIdFactura());

        movimientoDAO.registrarMovimiento(movimiento);

    }
}

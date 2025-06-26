package com.minimarket.app.controlador;

import com.minimarket.app.dao.FacturaElectronicaDAO;
import com.minimarket.app.modelo.FacturaElectronica;
import java.sql.SQLException;
import java.util.List;

public class FacturaElectronicaController {
    private final FacturaElectronicaDAO dao;

    public FacturaElectronicaController(FacturaElectronicaDAO dao) {
        this.dao = dao;
    }

    // Obtener todas las facturas
    public List<FacturaElectronica> obtenerTodas() {
        try {
            return dao.obtenerTodas();
        } catch (SQLException e) {
            System.err.println("Error al obtener facturas: " + e.getMessage());
            return List.of(); // Lista vacía en caso de error
        }
    }

    // Buscar por ID
    public FacturaElectronica obtenerPorId(int id) {
        try {
            return dao.obtenerPorId(id);
        } catch (SQLException e) {
            System.err.println("Error al buscar factura: " + e.getMessage());
            return null;
        }
    }

    // Crear nueva factura (con validación)
    public boolean crear(FacturaElectronica factura) {
        if (factura == null || factura.getCodigoAutorizacion() == null) {
            System.err.println("Datos de factura inválidos");
            return false;
        }
        try {
            return dao.agregar(factura);
        } catch (SQLException e) {
            System.err.println("Error al crear factura: " + e.getMessage());
            return false;
        }
    }

    // Actualizar factura
    public boolean actualizar(FacturaElectronica factura) {
        if (factura == null || factura.getIdFacturaElectronica() <= 0) {
            System.err.println("ID de factura inválido");
            return false;
        }
        try {
            return dao.actualizar(factura);
        } catch (SQLException e) {
            System.err.println("Error al actualizar factura: " + e.getMessage());
            return false;
        }
    }

    // Eliminar factura
    public boolean eliminar(int id) {
        try {
            return dao.eliminar(id);
        } catch (SQLException e) {
            System.err.println("Error al eliminar factura: " + e.getMessage());
            return false;
        }
    }
}
package com.minimarket.app.test;

import com.minimarket.app.dao.AbonoCuentaDAO;
import com.minimarket.app.modelo.AbonoCuenta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class TestAbono {
    public static void main(String[] args) {
        AbonoCuentaDAO abonoDAO = new AbonoCuentaDAO();

        // Crear un nuevo abono
        AbonoCuenta abono = new AbonoCuenta(1, new BigDecimal("50000"), LocalDate.now(), "Abono de prueba");

        // Guardar en la base de datos
        boolean exito = abonoDAO.guardarAbono(abono);
        System.out.println("Abono guardado: " + exito);
        System.out.println("ID generado: " + abono.getId());

        // Mostrar todos los abonos
        List<AbonoCuenta> abonos = abonoDAO.obtenerTodosAbonos();
        for (AbonoCuenta a : abonos) {
            System.out.println("ID: " + a.getId()
                    + " | Cuenta: " + a.getIdCuenta()
                    + " | Monto: " + a.getMonto()
                    + " | Fecha: " + a.getFecha()
                    + " | Descripción: " + a.getDescripcion());
        }
    }
}

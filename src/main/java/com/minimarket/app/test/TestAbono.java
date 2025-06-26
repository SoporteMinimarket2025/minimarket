package com.minimarket.app.test;

import java.util.Date;
import java.util.List;
import java.math.BigDecimal; // Importa BigDecimal
import com.minimarket.app.dao.AbonoCuentaDAO;
import com.minimarket.app.modelo.AbonoCuenta;

public class TestAbono {
    public static void main(String[] args) {
        AbonoCuentaDAO abonoDAO = new AbonoCuentaDAO();

        // Prueba: Agregar un nuevo abono
        // Convierte el monto de double a BigDecimal
        BigDecimal monto = new BigDecimal(500.0);  // Convierte el monto de double a BigDecimal
        AbonoCuenta nuevaAbono = new AbonoCuenta(1, monto, new Date()); // Ahora pasamos el objeto correcto
        abonoDAO.agregarAbonoCuenta(nuevaAbono); // Ahora pasamos el objeto correctamente
        System.out.println("Abono agregado con éxito!\n");

        // Prueba: Obtener todos los abonos
        List<AbonoCuenta> listaAbonos = abonoDAO.obtenerAbonos();
        System.out.println("Lista de abonos en la base de datos:");
        for (AbonoCuenta abono : listaAbonos) {
            System.out.println(abono);
        }
    }
}

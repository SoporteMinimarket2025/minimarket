package com.minimarket.app;

import com.minimarket.app.config.ConexionDB;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        // Obtener la conexión a la base de datos
        Connection conn = ConexionDB.obtenerConexion();

        if (conn != null) {
            // Aquí puedes continuar con la lógica de tu aplicación que requiere conexión a la base de datos
            // Por ejemplo, crear tablas, insertar datos, etc.

            // No olvides cerrar la conexión cuando ya no la necesites
            ConexionDB.cerrarConexion(conn);
        } else {
            System.out.println("No se pudo establecer la conexión a la base de datos.");
        }
    }
}

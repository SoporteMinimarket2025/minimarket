package com.minimarket.app.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    // Datos de conexión
    private static final String URL = "jdbc:mysql://localhost:3306/minimarket?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    // Cambia según tu configuración
    private static final String USUARIO = "root";  // Cambia según tu configuración
    private static final String PASSWORD = "0000";  // Cambia según tu configuración

    /**
     * Método estático para obtener una conexión a la base de datos.
     *
     * @return La conexión a la base de datos, o null si no se puede establecer la conexión.
     */
    public static Connection obtenerConexion() {
        Connection conn = null;
        try {
            // Cargar el driver de MySQL (opcional dependiendo de la configuración)
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establecer la conexión con la base de datos
            conn = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            System.out.println("Conexión establecida con éxito.");

        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos.");
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            System.err.println("Driver JDBC no encontrado.");
            e.printStackTrace();
        }

        return conn;
    }

    /**
     * Método para cerrar la conexión con la base de datos.
     *
     * @param conn La conexión que se desea cerrar.
     */
    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("Conexión cerrada correctamente.");
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión.");
                e.printStackTrace();
            }
        }
    }
}

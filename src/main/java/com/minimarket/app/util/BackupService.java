package com.minimarket.app.util;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Servicio para realizar copias de seguridad
 * de la base de datos del sistema Minimarket
 */
public class BackupService {

    public static boolean realizarBackup() {

        try {
            // 🔐 Credenciales MySQL
            String usuario = "root";
            String password = "root";
            String baseDatos = "minimarket";

            // 📍 Ruta a mysqldump (según tu PC)
            String rutaMysqlDump =
                    "C:\\Archivos de programa\\MySQL\\MySQL Server 8.0\\bin\\mysqldump.exe";

            // 📁 Carpeta donde se guardan los backups
            File carpeta = new File("C:\\Minimarket\\backups");
            if (!carpeta.exists()) {
                carpeta.mkdirs();
            }

            // 🕒 Nombre del archivo con fecha y hora
            String fecha = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
            String archivo = carpeta.getAbsolutePath()
                    + "\\backup_" + fecha + ".sql";

            // ⚙️ Comando
            String comando = String.format(
                    "\"%s\" -u%s -p%s %s -r \"%s\"",
                    rutaMysqlDump, usuario, password, baseDatos, archivo
            );

            // ▶️ Ejecutar
            Process process = Runtime.getRuntime().exec(comando);
            int resultado = process.waitFor();

            // 0 = éxito
            return resultado == 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

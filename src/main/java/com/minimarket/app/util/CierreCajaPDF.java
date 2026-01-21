package com.minimarket.app.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import com.minimarket.app.dao.CierreCajaDAO;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Generador PDF - Cierre de Caja Diario
 */
public class CierreCajaPDF {

    public static void generar(String nombreUsuario) {

        CierreCajaDAO dao = new CierreCajaDAO();

        double ventas = dao.totalVentasHoy();
        double devoluciones = dao.totalDevolucionesHoy();
        double ventasNetas = ventas - devoluciones;
        int cantidadVentas = dao.cantidadVentasHoy();

        String fecha = LocalDate.now().toString();
        String hora = LocalTime.now().withNano(0).toString();

        // Ruta completa a la carpeta "reportes" dentro del proyecto
        String rutaCarpeta = System.getProperty("user.dir") + File.separator + "reportes";

        // Crear carpeta "reportes" si no existe
        File directorio = new File(rutaCarpeta);
        if (!directorio.exists()) {
            directorio.mkdirs();
        }

        // Archivo PDF dentro de la carpeta "reportes"
        String nombreArchivo = rutaCarpeta + File.separator + "Cierre_Caja_" + fecha + ".pdf";

        try {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(nombreArchivo));
            document.open();

            // Fuentes
            Font titulo = new Font(Font.HELVETICA, 16, Font.BOLD);
            Font normal = new Font(Font.HELVETICA, 11);

            // TÍTULO
            Paragraph tituloPdf = new Paragraph("CIERRE DE CAJA DIARIO", titulo);
            tituloPdf.setAlignment(Element.ALIGN_CENTER);
            document.add(tituloPdf);
            document.add(new Paragraph(" "));

            // INFO GENERAL
            document.add(new Paragraph("Fecha: " + fecha, normal));
            document.add(new Paragraph("Hora: " + hora, normal));
            document.add(new Paragraph("Usuario: " + nombreUsuario, normal));
            document.add(new Paragraph(" "));

            // TABLA
            PdfPTable tabla = new PdfPTable(2);
            tabla.setWidthPercentage(100);

            tabla.addCell("Concepto");
            tabla.addCell("Valor");

            tabla.addCell("Total Ventas");
            tabla.addCell("$ " + ventas);

            tabla.addCell("Total Devoluciones");
            tabla.addCell("$ " + devoluciones);

            tabla.addCell("Ventas Netas");
            tabla.addCell("$ " + ventasNetas);

            tabla.addCell("Cantidad de Ventas");
            tabla.addCell(String.valueOf(cantidadVentas));

            document.add(tabla);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Firma Responsable: ____________________________", normal));

            document.close();

            System.out.println("PDF generado correctamente en: " + nombreArchivo);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

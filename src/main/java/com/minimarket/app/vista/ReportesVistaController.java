package com.minimarket.app.vista;

import com.minimarket.app.servicio.ReporteService;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;

import java.time.LocalDate;
import java.util.List;

public class ReportesVistaController {

    @FXML private DatePicker datePickerFecha;
    @FXML private TextArea txtResultados;

    private final ReporteService reporteService = new ReporteService();

    @FXML
    private void onGenerarReporte() {
        LocalDate fecha = datePickerFecha.getValue();
        if (fecha == null) {
            txtResultados.setText("Por favor selecciona una fecha.");
            return;
        }

        int totalVentas = reporteService.obtenerTotalVentasPorFecha(fecha);
        double totalFacturado = reporteService.obtenerTotalFacturadoPorFecha(fecha);
        List<String> topProductos = reporteService.obtenerProductosMasVendidos();

        StringBuilder reporte = new StringBuilder();
        reporte.append("📅 Fecha: ").append(fecha).append("\n");
        reporte.append("🧾 Total Ventas: ").append(totalVentas).append("\n");
        reporte.append("💲 Total Facturado: $").append(totalFacturado).append("\n\n");
        reporte.append("📦 Productos más vendidos:\n");

        topProductos.forEach(p -> reporte.append(" • ").append(p).append("\n"));

        txtResultados.setText(reporte.toString());
    }
}

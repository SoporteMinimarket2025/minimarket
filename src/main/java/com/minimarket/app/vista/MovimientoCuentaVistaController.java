package com.minimarket.app.vista;

import com.minimarket.app.dao.MovimientoCuentaDAO;
import com.minimarket.app.modelo.MovimientoCuenta;
import com.minimarket.app.modelo.TipoMovimiento;
import com.minimarket.app.dao.CuentaDAO;
import com.minimarket.app.modelo.Cuenta;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;


import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MovimientoCuentaVistaController {

    @FXML private TextField txtCuentaId;
    @FXML private DatePicker dpDesde;
    @FXML private DatePicker dpHasta;
    @FXML private ComboBox<Object> cbxTipo;
    @FXML private TextField txtCuentaIdAbono;
    @FXML private TextField txtMontoAbono;
    @FXML private TextField txtIdentificacionCliente;



    @FXML private TableView<MovimientoCuenta> tablaMovimientos;
    @FXML private TableColumn<MovimientoCuenta, TipoMovimiento> colTipo;
    @FXML private TableColumn<MovimientoCuenta, String> colFecha;
    @FXML private TableColumn<MovimientoCuenta, String> colObservacion;
    @FXML private TableColumn<MovimientoCuenta, BigDecimal> colMonto;
    @FXML private TableColumn<MovimientoCuenta, Void> colEliminar;

    @FXML private Label lblTotalCompra;
    @FXML private Label lblTotalAbono;
    @FXML private Label lblSaldo;

    private final MovimientoCuentaDAO movimientoDAO = new MovimientoCuentaDAO();
    private final ObservableList<MovimientoCuenta> movimientos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colTipo.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getTipo()));
        colFecha.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFecha().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        colObservacion.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getObservacion()));
        colMonto.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getMonto()));

        cbxTipo.setItems(FXCollections.observableArrayList("TODOS", TipoMovimiento.CREDITO, TipoMovimiento.ABONO));
        cbxTipo.getSelectionModel().selectFirst();

        agregarBotonEliminar();
        cargarMovimientos();
    }

    private void cargarMovimientos() {
        movimientos.setAll(movimientoDAO.obtenerTodos());
        tablaMovimientos.setItems(movimientos);
        calcularTotales(movimientos);
    }

    @FXML
    private void onBuscarMovimientos() {
        List<MovimientoCuenta> filtrados = new ArrayList<>(movimientos);

        // Filtrar por cuenta ID
        String cuentaIdText = txtCuentaId.getText().trim();
        if (!cuentaIdText.isEmpty()) {
            try {
                int cuentaId = Integer.parseInt(cuentaIdText);
                filtrados = filtrados.stream()
                        .filter(m -> m.getCuentaId() == cuentaId)
                        .collect(Collectors.toList());
            } catch (NumberFormatException e) {
                mostrarAlerta("ID Cuenta inválido", Alert.AlertType.WARNING);
                return;
            }
        }

        // Filtrar por tipo
        Object tipoSeleccionado = cbxTipo.getValue();
        if (tipoSeleccionado instanceof TipoMovimiento tipo) {
            filtrados = filtrados.stream()
                    .filter(m -> m.getTipo() == tipo)
                    .collect(Collectors.toList());
        }

        // Filtrar por fecha
        if (dpDesde.getValue() != null) {
            LocalDate desde = dpDesde.getValue();
            filtrados = filtrados.stream()
                    .filter(m -> m.getFecha().toLocalDate().compareTo(desde) >= 0)
                    .collect(Collectors.toList());
        }
        if (dpHasta.getValue() != null) {
            LocalDate hasta = dpHasta.getValue();
            filtrados = filtrados.stream()
                    .filter(m -> m.getFecha().toLocalDate().compareTo(hasta) <= 0)
                    .collect(Collectors.toList());
        }

        tablaMovimientos.setItems(FXCollections.observableArrayList(filtrados));
        calcularTotales(filtrados);
    }

    private void calcularTotales(List<MovimientoCuenta> lista) {
        BigDecimal totalCredito = BigDecimal.ZERO;
        BigDecimal totalAbono = BigDecimal.ZERO;

        for (MovimientoCuenta mov : lista) {
            if (mov.getTipo() == TipoMovimiento.CREDITO) {
                totalCredito = totalCredito.add(mov.getMonto());
            } else if (mov.getTipo() == TipoMovimiento.ABONO) {
                totalAbono = totalAbono.add(mov.getMonto());
            }
        }

        lblTotalCompra.setText(String.format("Total Crédito: $%.2f", totalCredito));
        lblTotalAbono.setText(String.format("Total Abono: $%.2f", totalAbono));
        lblSaldo.setText(String.format("Saldo: $%.2f", totalAbono.subtract(totalCredito)));
    }

    private void agregarBotonEliminar() {
        colEliminar.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("X");

            {
                btn.setOnAction(event -> {
                    MovimientoCuenta mov = getTableView().getItems().get(getIndex());
                    if (movimientoDAO.eliminarMovimiento(mov.getIdMovimiento())) {
                        movimientos.remove(mov);
                        tablaMovimientos.getItems().remove(mov);
                        calcularTotales(tablaMovimientos.getItems());
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        });
    }

    @FXML
    private void onEliminarTodos() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar todos los movimientos visibles?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                for (MovimientoCuenta mov : new ArrayList<>(tablaMovimientos.getItems())) {
                    movimientoDAO.eliminarMovimiento(mov.getIdMovimiento());
                    movimientos.remove(mov);
                }
                cargarMovimientos();
            }
        });
    }

    @FXML
    private void onExportarExcel() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar como Excel");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo Excel", "*.xlsx"));
        java.io.File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Movimientos");

                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("ID");
                header.createCell(1).setCellValue("Cuenta");
                header.createCell(2).setCellValue("Tipo");
                header.createCell(3).setCellValue("Monto");
                header.createCell(4).setCellValue("Fecha");
                header.createCell(5).setCellValue("Observación");

                List<MovimientoCuenta> lista = tablaMovimientos.getItems();
                for (int i = 0; i < lista.size(); i++) {
                    MovimientoCuenta mov = lista.get(i);
                    Row row = sheet.createRow(i + 1);
                    row.createCell(0).setCellValue(mov.getIdMovimiento());
                    row.createCell(1).setCellValue(mov.getCuentaId());
                    row.createCell(2).setCellValue(mov.getTipo().toString());
                    row.createCell(3).setCellValue(mov.getMonto().doubleValue());
                    row.createCell(4).setCellValue(mov.getFecha().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                    row.createCell(5).setCellValue(mov.getObservacion());
                }

                try (FileOutputStream fos = new FileOutputStream(file)) {
                    workbook.write(fos);
                }

                mostrarAlerta("Archivo exportado correctamente", Alert.AlertType.INFORMATION);

            } catch (IOException e) {
                mostrarAlerta("Error al exportar Excel: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void mostrarAlerta(String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle("Mensaje");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    @FXML
    private void onRegistrarAbono() {
        try {
            String identificacion = txtIdentificacionCliente.getText().trim();
            BigDecimal monto = new BigDecimal(txtMontoAbono.getText().trim());

            if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                mostrarAlerta("El monto debe ser mayor que cero", Alert.AlertType.WARNING);
                return;
            }

            var cuentaDAO = new CuentaDAO();
            var cuenta = cuentaDAO.obtenerCuentaPorIdentificacionCliente(identificacion);
            if (cuenta == null) {
                mostrarAlerta("No se encontró ninguna cuenta con esa identificación", Alert.AlertType.WARNING);
                return;
            }

            int cuentaId = cuenta.getIdCuenta();

            // Actualizar saldo
            BigDecimal nuevoSaldo = cuenta.getSaldo().subtract(monto);
            cuentaDAO.actualizarSaldo(cuentaId, nuevoSaldo);

            // Registrar movimiento
            MovimientoCuenta abono = new MovimientoCuenta();
            abono.setCuentaId(cuentaId);
            abono.setMonto(monto);
            abono.setFecha(java.time.LocalDateTime.now());
            abono.setTipo(TipoMovimiento.ABONO);
            abono.setObservacion("Abono por identificación");

            movimientoDAO.registrarMovimiento(abono);

            // Refrescar datos
            cargarMovimientos();
            mostrarAlerta("Abono registrado exitosamente", Alert.AlertType.INFORMATION);

        } catch (NumberFormatException e) {
            mostrarAlerta("Monto inválido", Alert.AlertType.ERROR);
        } catch (Exception e) {
            mostrarAlerta("Error al registrar abono: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

}



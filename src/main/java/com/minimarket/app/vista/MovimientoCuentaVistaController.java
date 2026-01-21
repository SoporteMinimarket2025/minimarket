package com.minimarket.app.vista;

import com.minimarket.app.dao.MovimientoCuentaDAO;
import com.minimarket.app.dao.CuentaDAO;
import com.minimarket.app.modelo.MovimientoCuenta;
import com.minimarket.app.modelo.TipoMovimiento;
import com.minimarket.app.modelo.Cuenta;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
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

/**
 * ============================================================
 * 🧾 CONTROLADOR: MovimientoCuentaVistaController
 * 📂 Módulo: Gestión de Movimientos de Cuenta (Créditos y Abonos)
 * ------------------------------------------------------------
 * 🚀 Funcionalidades:
 *  - Consultar movimientos por identificación cliente
 *  - Filtrar por tipo y rango de fechas
 *  - Registrar abonos
 *  - Calcular totales y saldo
 *  - Exportar movimientos a Excel
 *  - Eliminar movimientos individual y masivamente
 * ============================================================
 */
public class MovimientoCuentaVistaController {

    // 🛠️ Campos UI - Elementos visibles en la interfaz
    @FXML private TextField txtIdentificacionCliente;   // 🆔 Input para búsqueda por cliente
    @FXML private DatePicker dpDesde;                   // 📅 Fecha inicial filtro
    @FXML private DatePicker dpHasta;                   // 📅 Fecha final filtro
    @FXML private ComboBox<Object> cbxTipo;             // 🗂️ Tipo de movimiento (Crédito/Abono/Todos)

    @FXML private TextField txtIdentificacionClienteAbono; // 🆔 Input para registro de abono
    @FXML private TextField txtMontoAbono;                 // 💰 Monto del abono

    // 📊 Tabla de movimientos
    @FXML private TableView<MovimientoCuenta> tablaMovimientos;
    @FXML private TableColumn<MovimientoCuenta, TipoMovimiento> colTipo;
    @FXML private TableColumn<MovimientoCuenta, String> colFecha;
    @FXML private TableColumn<MovimientoCuenta, String> colObservacion;
    @FXML private TableColumn<MovimientoCuenta, BigDecimal> colMonto;
    @FXML private TableColumn<MovimientoCuenta, Void> colEliminar;

    // 📌 Etiquetas para totales y saldo
    @FXML private Label lblTotalCompra;  // Total Créditos
    @FXML private Label lblTotalAbono;   // Total Abonos
    @FXML private Label lblSaldo;        // Saldo actual

    // 🗃️ DAO y datos para manejar movimientos
    private final MovimientoCuentaDAO movimientoDAO = new MovimientoCuentaDAO();
    private final ObservableList<MovimientoCuenta> movimientos = FXCollections.observableArrayList();

    // ⚙️ Método que se ejecuta al cargar la vista
    @FXML
    public void initialize() {
        // Configurar las columnas de la tabla con valores de cada movimiento
        colTipo.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getTipo()));
        colFecha.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFecha().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        colObservacion.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getObservacion()));
        colMonto.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getMonto()));

        // 👉 Inicializamos ComboBox con opciones y seleccionamos "TODOS"
        cbxTipo.setItems(FXCollections.observableArrayList("TODOS", TipoMovimiento.CREDITO, TipoMovimiento.ABONO));
        cbxTipo.getSelectionModel().selectFirst();

        // 🗑️ Agregamos botón para eliminar movimientos en la tabla
        agregarBotonEliminar();

        // 🔄 Cargamos movimientos desde DAO para mostrar inicialmente
        cargarMovimientos();
    }

    // 🔄 Cargar todos los movimientos desde la base de datos
    private void cargarMovimientos() {
        movimientos.setAll(movimientoDAO.obtenerTodos());
        tablaMovimientos.setItems(movimientos);
        calcularTotales(movimientos);
    }

    // 🔍 Buscar movimientos según filtros aplicados
    @FXML
    private void onBuscarMovimientos() {
        List<MovimientoCuenta> filtrados = new ArrayList<>(movimientos);

        String identificacion = txtIdentificacionCliente.getText().trim();

        // Si el usuario ingresó una identificación válida
        if (!identificacion.isEmpty()) {
            var cuentaDAO = new CuentaDAO();
            Cuenta cuenta = cuentaDAO.obtenerCuentaPorIdentificacionCliente(identificacion);

            if (cuenta == null) {
                mostrarAlerta("❌ No se encontró ninguna cuenta para esta identificación.", Alert.AlertType.WARNING);
                return;
            }

            int cuentaId = cuenta.getIdCuenta();
            filtrados = filtrados.stream()
                    .filter(m -> m.getCuentaId() == cuentaId)
                    .collect(Collectors.toList());
        }

        // Filtrar por tipo de movimiento (Crédito o Abono)
        Object tipoSeleccionado = cbxTipo.getValue();
        if (tipoSeleccionado instanceof TipoMovimiento tipo) {
            filtrados = filtrados.stream()
                    .filter(m -> m.getTipo() == tipo)
                    .collect(Collectors.toList());
        }

        // Filtrar por rango de fechas (desde)
        if (dpDesde.getValue() != null) {
            LocalDate desde = dpDesde.getValue();
            filtrados = filtrados.stream()
                    .filter(m -> m.getFecha().toLocalDate().compareTo(desde) >= 0)
                    .collect(Collectors.toList());
        }

        // Filtrar por rango de fechas (hasta)
        if (dpHasta.getValue() != null) {
            LocalDate hasta = dpHasta.getValue();
            filtrados = filtrados.stream()
                    .filter(m -> m.getFecha().toLocalDate().compareTo(hasta) <= 0)
                    .collect(Collectors.toList());
        }

        // Actualizar tabla y calcular totales con resultados filtrados
        tablaMovimientos.setItems(FXCollections.observableArrayList(filtrados));
        calcularTotales(filtrados);
    }

    // 💰 Calcular totales y saldo según lista de movimientos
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

        lblTotalCompra.setText(String.format("$%.2f", totalCredito));
        lblTotalAbono.setText(String.format("$%.2f", totalAbono));
        lblSaldo.setText(String.format("$%.2f", totalCredito.subtract(totalAbono)));
    }

    // 🗑️ Crear botón para eliminar movimiento en cada fila de la tabla
    private void agregarBotonEliminar() {
        colEliminar.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("❌");

            {
                btn.setOnAction(event -> {
                    MovimientoCuenta mov = getTableView().getItems().get(getIndex());
                    if (movimientoDAO.eliminarMovimiento(mov.getIdMovimiento())) {
                        movimientos.remove(mov);
                        tablaMovimientos.getItems().remove(mov);
                        calcularTotales(tablaMovimientos.getItems());
                        mostrarAlerta("🗑️ Movimiento eliminado exitosamente.", Alert.AlertType.INFORMATION);
                    }
                });
                btn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    // 🧹 Eliminar todos los movimientos visibles en la tabla
    @FXML
    private void onEliminarTodos() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "⚠️ ¿Eliminar todos los movimientos visibles?", ButtonType.YES, ButtonType.NO);

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                for (MovimientoCuenta mov : new ArrayList<>(tablaMovimientos.getItems())) {
                    movimientoDAO.eliminarMovimiento(mov.getIdMovimiento());
                }
                cargarMovimientos();
                mostrarAlerta("🧹 Todos los movimientos visibles han sido eliminados.", Alert.AlertType.INFORMATION);
            }
        });
    }

    // 📤 Exportar los movimientos visibles a un archivo Excel (.xlsx)
    @FXML
    private void onExportarExcel() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar como Excel");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo Excel", "*.xlsx"));
        java.io.File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Movimientos");

                // 🗂️ Crear fila cabecera con títulos
                Row header = sheet.createRow(0);
                header.createCell(0).setCellValue("ID Movimiento");
                header.createCell(1).setCellValue("Cuenta");
                header.createCell(2).setCellValue("Tipo");
                header.createCell(3).setCellValue("Monto");
                header.createCell(4).setCellValue("Fecha");
                header.createCell(5).setCellValue("Observación");

                // 📑 Agregar datos de movimientos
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

                // 💾 Guardar archivo Excel
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    workbook.write(fos);
                }

                mostrarAlerta("✅ Archivo exportado correctamente.", Alert.AlertType.INFORMATION);

            } catch (IOException e) {
                mostrarAlerta("❌ Error al exportar: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    // ➕ Registrar un abono nuevo para la cuenta especificada
    @FXML
    private void onRegistrarAbono() {
        try {
            String identificacion = txtIdentificacionClienteAbono.getText().trim();
            BigDecimal monto = new BigDecimal(txtMontoAbono.getText().trim());

            // Validar monto positivo
            if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                mostrarAlerta("⚠️ El monto debe ser mayor que cero.", Alert.AlertType.WARNING);
                return;
            }

            // Obtener cuenta por identificación
            CuentaDAO cuentaDAO = new CuentaDAO();
            Cuenta cuenta = cuentaDAO.obtenerCuentaPorIdentificacionCliente(identificacion);

            if (cuenta == null) {
                mostrarAlerta("❌ No se encontró ninguna cuenta con esa identificación.", Alert.AlertType.WARNING);
                return;
            }

            // Actualizar saldo restando el abono
            BigDecimal nuevoSaldo = cuenta.getSaldo().subtract(monto);
            cuentaDAO.actualizarSaldo(cuenta.getIdCuenta(), nuevoSaldo);

            // Crear y registrar movimiento de abono
            MovimientoCuenta abono = new MovimientoCuenta();
            abono.setCuentaId(cuenta.getIdCuenta());
            abono.setMonto(monto);
            abono.setFecha(java.time.LocalDateTime.now());
            abono.setTipo(TipoMovimiento.ABONO);
            abono.setObservacion("Abono registrado por el cliente.");

            movimientoDAO.registrarMovimiento(abono);

            // Actualizar vista y mostrar mensaje
            cargarMovimientos();
            mostrarAlerta("✅ Abono registrado exitosamente.", Alert.AlertType.INFORMATION);

        } catch (NumberFormatException e) {
            mostrarAlerta("❌ Monto inválido.", Alert.AlertType.ERROR);
        } catch (Exception e) {
            mostrarAlerta("❌ Error al registrar abono: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    // 🛎️ Método para mostrar alertas informativas o de error
    private void mostrarAlerta(String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle("Mensaje del Sistema");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

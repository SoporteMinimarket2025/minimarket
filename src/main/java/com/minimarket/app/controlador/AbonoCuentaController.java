package com.minimarket.app.controlador;

import com.minimarket.app.dao.AbonoCuentaDAO;
import com.minimarket.app.modelo.AbonoCuenta;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.StringConverter;

public class AbonoCuentaController {

    // Componentes UI
    @FXML private TextField txtIdCuenta;
    @FXML private TextField txtMonto;
    @FXML private DatePicker dpFecha;
    @FXML private TextArea txtDescripcion;
    @FXML private TableView<AbonoCuenta> tblAbonos;
    @FXML private TableColumn<AbonoCuenta, Integer> colId;
    @FXML private TableColumn<AbonoCuenta, Integer> colIdCuenta;
    @FXML private TableColumn<AbonoCuenta, BigDecimal> colMonto;
    @FXML private TableColumn<AbonoCuenta, LocalDate> colFecha;
    @FXML private TableColumn<AbonoCuenta, String> colDescripcion;
    @FXML private Label lblMensaje;

    // Dependencias y configuraciones
    private final AbonoCuentaDAO abonoDAO = new AbonoCuentaDAO();
    private final ObservableList<AbonoCuenta> abonosList = FXCollections.observableArrayList();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        configurarValidaciones();
        configurarTabla();
        cargarAbonos();
        configurarListeners();
    }

    private void configurarValidaciones() {
        // Validación para ID de cuenta (solo números)
        TextFormatter<String> idFormatter = new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d*") ? change : null);
        txtIdCuenta.setTextFormatter(idFormatter);

        // Validación para monto (decimal)
        TextFormatter<String> montoFormatter = new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d*(\\.\\d*)?") ? change : null);
        txtMonto.setTextFormatter(montoFormatter);

        // Configurar formato de fecha
        dpFecha.setConverter(new LocalDateConverter());
    }

    private class LocalDateConverter extends StringConverter<LocalDate> {
        @Override
        public String toString(LocalDate date) {
            return date != null ? dateFormatter.format(date) : "";
        }

        @Override
        public LocalDate fromString(String string) {
            try {
                return string != null && !string.isEmpty()
                        ? LocalDate.parse(string, dateFormatter)
                        : null;
            } catch (Exception e) {
                return null;
            }
        }
    }

    private void configurarTabla() {
        // Configurar columnas
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colIdCuenta.setCellValueFactory(new PropertyValueFactory<>("idCuenta"));
        colMonto.setCellValueFactory(new PropertyValueFactory<>("monto"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));

        // Formateador para fecha
        colFecha.setCellFactory(new Callback<TableColumn<AbonoCuenta, LocalDate>, TableCell<AbonoCuenta, LocalDate>>() {
            @Override
            public TableCell<AbonoCuenta, LocalDate> call(TableColumn<AbonoCuenta, LocalDate> param) {
                return new TableCell<AbonoCuenta, LocalDate>() {
                    @Override
                    protected void updateItem(LocalDate fecha, boolean empty) {
                        super.updateItem(fecha, empty);
                        setText(empty || fecha == null ? null : dateFormatter.format(fecha));
                    }
                };
            }
        });

        // Formateador para monto
        colMonto.setCellFactory(new Callback<TableColumn<AbonoCuenta, BigDecimal>, TableCell<AbonoCuenta, BigDecimal>>() {
            @Override
            public TableCell<AbonoCuenta, BigDecimal> call(TableColumn<AbonoCuenta, BigDecimal> param) {
                return new TableCell<AbonoCuenta, BigDecimal>() {
                    @Override
                    protected void updateItem(BigDecimal monto, boolean empty) {
                        super.updateItem(monto, empty);
                        setText(empty || monto == null ? null : String.format("%,.2f", monto));
                    }
                };
            }
        });
    }

    private void configurarListeners() {
        tblAbonos.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        cargarDatosAbonoSeleccionado(newSelection);
                    }
                });
    }

    private void cargarDatosAbonoSeleccionado(AbonoCuenta abono) {
        txtIdCuenta.setText(String.valueOf(abono.getIdCuenta()));
        txtMonto.setText(abono.getMonto().toString());
        dpFecha.setValue(abono.getFecha());
        txtDescripcion.setText(abono.getDescripcion());
    }

    private void cargarAbonos() {
        try {
            abonosList.setAll(abonoDAO.obtenerTodosAbonos());
            tblAbonos.setItems(abonosList);
        } catch (Exception e) {
            mostrarError("Error al cargar abonos", e);
        }
    }

    @FXML
    private void guardarAbono() {
        if (!validarCampos()) return;

        try {
            AbonoCuenta abono = new AbonoCuenta();
            abono.setIdCuenta(Integer.parseInt(txtIdCuenta.getText()));
            abono.setMonto(new BigDecimal(txtMonto.getText()));
            abono.setFecha(dpFecha.getValue());
            abono.setDescripcion(txtDescripcion.getText().trim());

            if (abonoDAO.guardarAbono(abono)) {
                mostrarMensaje("Abono registrado exitosamente", "green");
                limpiarCampos();
                cargarAbonos();
            } else {
                mostrarMensaje("Error al guardar el abono", "red");
            }
        } catch (Exception e) {
            mostrarError("Error al guardar abono", e);
        }
    }

    @FXML
    private void actualizarAbono() {
        AbonoCuenta seleccionado = tblAbonos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un abono para editar", "orange");
            return;
        }

        if (!validarCampos()) return;

        try {
            seleccionado.setIdCuenta(Integer.parseInt(txtIdCuenta.getText()));
            seleccionado.setMonto(new BigDecimal(txtMonto.getText()));
            seleccionado.setFecha(dpFecha.getValue());
            seleccionado.setDescripcion(txtDescripcion.getText().trim());

            if (abonoDAO.actualizarAbono(seleccionado)) {
                mostrarMensaje("Abono actualizado exitosamente", "green");
                cargarAbonos();
            } else {
                mostrarMensaje("Error al actualizar el abono", "red");
            }
        } catch (Exception e) {
            mostrarError("Error al actualizar abono", e);
        }
    }

    @FXML
    private void eliminarAbono() {
        AbonoCuenta seleccionado = tblAbonos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un abono para eliminar", "orange");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar eliminación");
        alert.setHeaderText("¿Está seguro de eliminar este abono?");
        alert.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (abonoDAO.eliminarAbono(seleccionado.getId())) {
                    mostrarMensaje("Abono eliminado exitosamente", "green");
                    cargarAbonos();
                    limpiarCampos();
                } else {
                    mostrarMensaje("Error al eliminar el abono", "red");
                }
            } catch (Exception e) {
                mostrarError("Error al eliminar abono", e);
            }
        }
    }

    private boolean validarCampos() {
        if (txtIdCuenta.getText().trim().isEmpty()) {
            mostrarMensaje("El ID de cuenta es requerido", "orange");
            return false;
        }

        if (txtMonto.getText().trim().isEmpty()) {
            mostrarMensaje("El monto es requerido", "orange");
            return false;
        }

        if (dpFecha.getValue() == null) {
            mostrarMensaje("La fecha es requerida", "orange");
            return false;
        }

        if (dpFecha.getValue().isAfter(LocalDate.now())) {
            mostrarMensaje("La fecha no puede ser futura", "orange");
            return false;
        }

        try {
            new BigDecimal(txtMonto.getText());
        } catch (NumberFormatException e) {
            mostrarMensaje("Formato de monto inválido", "orange");
            return false;
        }

        return true;
    }

    private void limpiarCampos() {
        txtIdCuenta.clear();
        txtMonto.clear();
        dpFecha.setValue(null);
        txtDescripcion.clear();
        tblAbonos.getSelectionModel().clearSelection();
    }

    private void mostrarMensaje(String mensaje, String color) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: " + color + ";");
    }

    private void mostrarError(String mensaje, Exception e) {
        mostrarMensaje(mensaje + ": " + e.getMessage(), "red");
        e.printStackTrace();
    }
}
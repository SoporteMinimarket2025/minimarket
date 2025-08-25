package com.minimarket.app.controlador;

import com.minimarket.app.dao.AbonoCuentaDAO;
import com.minimarket.app.modelo.AbonoCuenta;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class AbonoCuentaController {

    @FXML private TextField txtIdCuenta;
    @FXML private TextField txtMonto;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtDescripcion;

    @FXML private TableView<AbonoCuenta> tablaAbonos;
    @FXML private TableColumn<AbonoCuenta, Integer> colId;
    @FXML private TableColumn<AbonoCuenta, Integer> colIdCuenta;
    @FXML private TableColumn<AbonoCuenta, BigDecimal> colMonto;
    @FXML private TableColumn<AbonoCuenta, LocalDate> colFecha;
    @FXML private TableColumn<AbonoCuenta, String> colDescripcion;

    private AbonoCuentaDAO abonoDAO = new AbonoCuentaDAO();
    private ObservableList<AbonoCuenta> listaAbonos = FXCollections.observableArrayList();

    // Para saber si se está actualizando
    private AbonoCuenta abonoSeleccionado = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getId()).asObject());
        colIdCuenta.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getIdCuenta()).asObject());
        colMonto.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getMonto()));
        colFecha.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getFecha()));
        colDescripcion.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDescripcion()));

        tablaAbonos.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                abonoSeleccionado = newSelection;
                txtIdCuenta.setText(String.valueOf(newSelection.getIdCuenta()));
                txtMonto.setText(newSelection.getMonto().toString());
                dpFecha.setValue(newSelection.getFecha());
                txtDescripcion.setText(newSelection.getDescripcion());
            }
        });

        cargarAbonos();
    }

    private void cargarAbonos() {
        listaAbonos.clear();
        List<AbonoCuenta> abonos = abonoDAO.obtenerTodosAbonos();
        listaAbonos.addAll(abonos);
        tablaAbonos.setItems(listaAbonos);
    }

    @FXML
    private void onAgregar() {
        try {
            if (txtIdCuenta.getText().isEmpty() || txtMonto.getText().isEmpty() || dpFecha.getValue() == null) {
                mostrarAlerta("Por favor completa todos los campos obligatorios.");
                return;
            }

            int idCuenta = Integer.parseInt(txtIdCuenta.getText());
            BigDecimal monto = new BigDecimal(txtMonto.getText());
            LocalDate fecha = dpFecha.getValue();
            String descripcion = txtDescripcion.getText();

            AbonoCuenta abono = new AbonoCuenta(idCuenta, monto, fecha, descripcion);

            if (abonoDAO.guardarAbono(abono)) {
                cargarAbonos();
                limpiarCampos();
                mostrarAlerta("Abono agregado correctamente.");
            } else {
                mostrarAlerta("Error al guardar abono.");
            }
        } catch (Exception e) {
            mostrarAlerta("Datos inválidos o incompletos.");
            e.printStackTrace();
        }
    }

    @FXML
    private void onActualizar() {
        if (abonoSeleccionado == null) {
            mostrarAlerta("Selecciona un abono para actualizar.");
            return;
        }

        try {
            int idCuenta = Integer.parseInt(txtIdCuenta.getText());
            BigDecimal monto = new BigDecimal(txtMonto.getText());
            LocalDate fecha = dpFecha.getValue();
            String descripcion = txtDescripcion.getText();

            AbonoCuenta abonoActualizado = new AbonoCuenta(abonoSeleccionado.getId(), idCuenta, monto, fecha, descripcion);

            if (abonoDAO.actualizarAbono(abonoActualizado)) {
                cargarAbonos();
                limpiarCampos();
                mostrarAlerta("Abono actualizado correctamente.");
            } else {
                mostrarAlerta("Error al actualizar el abono.");
            }
        } catch (Exception e) {
            mostrarAlerta("Datos inválidos.");
        }
    }

    @FXML
    private void onEliminar() {
        AbonoCuenta seleccionado = tablaAbonos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            if (abonoDAO.eliminarAbono(seleccionado.getId())) {
                cargarAbonos();
                mostrarAlerta("Abono eliminado correctamente.");
                limpiarCampos();
            } else {
                mostrarAlerta("Error al eliminar abono.");
            }
        } else {
            mostrarAlerta("Selecciona un abono para eliminar.");
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarCampos();
    }

    private void limpiarCampos() {
        txtIdCuenta.clear();
        txtMonto.clear();
        dpFecha.setValue(null);
        txtDescripcion.clear();
        abonoSeleccionado = null;
        tablaAbonos.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

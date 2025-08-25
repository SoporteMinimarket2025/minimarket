package com.minimarket.app.vista;

import com.minimarket.app.modelo.Proveedor;
import com.minimarket.app.controlador.ProveedorController;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ProveedorVistaController {

    @FXML private TextField txtNombre, txtTelefono, txtCorreo, txtDireccion, txtRunt;
    @FXML private TableView<Proveedor> tablaProveedores;
    @FXML private TableColumn<Proveedor, Integer> colId;
    @FXML private TableColumn<Proveedor, String> colNombre, colTelefono, colCorreo, colDireccion, colRunt;
    @FXML private TableColumn<Proveedor, Boolean> colActivo;

    private final ProveedorController proveedorController = new ProveedorController();
    private ObservableList<Proveedor> listaProveedores;

    @FXML
    public void initialize() {
        listaProveedores = FXCollections.observableArrayList(proveedorController.obtenerTodosProveedores());

        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()).asObject());
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colTelefono.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTelefono()));
        colCorreo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCorreo()));
        colDireccion.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDireccion()));
        colRunt.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRunt()));
        colActivo.setCellValueFactory(cell -> new SimpleBooleanProperty(cell.getValue().isActivo()).asObject());

        tablaProveedores.setItems(listaProveedores);
    }

    @FXML
    private void onAgregar() {
        if (validarCampos()) {
            boolean ok = proveedorController.crearProveedor(
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText(),
                    txtDireccion.getText(),
                    txtRunt.getText()
            );
            if (ok) {
                mostrarMensaje("Proveedor agregado exitosamente.");
                recargarTabla();
                limpiarCampos();
            } else {
                mostrarMensaje("Error al agregar proveedor.");
            }
        }
    }

    @FXML
    private void onActualizar() {
        Proveedor seleccionado = tablaProveedores.getSelectionModel().getSelectedItem();
        if (seleccionado != null && validarCampos()) {
            boolean ok = proveedorController.actualizarProveedor(
                    seleccionado.getId(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText(),
                    txtDireccion.getText(),
                    txtRunt.getText(),
                    true
            );
            if (ok) {
                mostrarMensaje("Proveedor actualizado correctamente.");
                recargarTabla();
                limpiarCampos();
            } else {
                mostrarMensaje("Error al actualizar proveedor.");
            }
        } else {
            mostrarMensaje("Selecciona un proveedor de la tabla.");
        }
    }

    @FXML
    private void onDesactivar() {
        Proveedor seleccionado = tablaProveedores.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            boolean ok = proveedorController.desactivarProveedor(seleccionado.getId());
            if (ok) {
                mostrarMensaje("Proveedor desactivado.");
                recargarTabla();
            } else {
                mostrarMensaje("Error al desactivar proveedor.");
            }
        } else {
            mostrarMensaje("Selecciona un proveedor de la tabla.");
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarCampos();
    }

    private boolean validarCampos() {
        return !txtNombre.getText().isBlank() &&
                !txtTelefono.getText().isBlank() &&
                !txtCorreo.getText().isBlank() &&
                !txtDireccion.getText().isBlank() &&
                !txtRunt.getText().isBlank();
    }

    private void limpiarCampos() {
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtDireccion.clear();
        txtRunt.clear();
        tablaProveedores.getSelectionModel().clearSelection();
    }

    private void recargarTabla() {
        listaProveedores.setAll(proveedorController.obtenerTodosProveedores());
    }

    private void mostrarMensaje(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(mensaje);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}

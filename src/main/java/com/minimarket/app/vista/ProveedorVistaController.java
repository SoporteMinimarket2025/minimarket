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

    // Campos de texto para ingresar o mostrar información del proveedor
    @FXML private TextField txtNombre, txtTelefono, txtCorreo, txtDireccion, txtRunt;

    // Tabla y columnas para mostrar la lista de proveedores
    @FXML private TableView<Proveedor> tablaProveedores;
    @FXML private TableColumn<Proveedor, Integer> colId;
    @FXML private TableColumn<Proveedor, String> colNombre, colTelefono, colCorreo, colDireccion, colRunt;
    @FXML private TableColumn<Proveedor, Boolean> colActivo;

    // Controlador que maneja la lógica de negocio para proveedores
    private final ProveedorController proveedorController = new ProveedorController();

    // Lista observable que alimenta la tabla con datos de proveedores
    private ObservableList<Proveedor> listaProveedores;

    /**
     * Método que se ejecuta automáticamente al cargar la vista.
     * Aquí inicializamos la tabla y cargamos los datos.
     */
    @FXML
    public void initialize() {
        // Obtener todos los proveedores desde el controlador
        listaProveedores = FXCollections.observableArrayList(proveedorController.obtenerTodosProveedores());

        // Configurar las columnas de la tabla para mostrar las propiedades del modelo Proveedor
        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()).asObject());
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colTelefono.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTelefono()));
        colCorreo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCorreo()));
        colDireccion.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDireccion()));
        colRunt.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRunt()));
        colActivo.setCellValueFactory(cell -> new SimpleBooleanProperty(cell.getValue().isActivo()).asObject());

        // Asignar la lista observable a la tabla
        tablaProveedores.setItems(listaProveedores);
    }

    /**
     * Acción para agregar un nuevo proveedor.
     * Valida los campos y llama al controlador para crear un nuevo registro.
     */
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
        } else {
            mostrarMensaje("Por favor, completa todos los campos.");
        }
    }

    /**
     * Acción para actualizar el proveedor seleccionado en la tabla.
     * Actualiza los datos con los valores de los campos de texto.
     */
    @FXML
    private void onActualizar() {
        Proveedor seleccionado = tablaProveedores.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            if (validarCampos()) {
                boolean ok = proveedorController.actualizarProveedor(
                        seleccionado.getId(),
                        txtNombre.getText(),
                        txtTelefono.getText(),
                        txtCorreo.getText(),
                        txtDireccion.getText(),
                        txtRunt.getText(),
                        true // Actualizamos como activo
                );
                if (ok) {
                    mostrarMensaje("Proveedor actualizado correctamente.");
                    recargarTabla();
                    limpiarCampos();
                } else {
                    mostrarMensaje("Error al actualizar proveedor.");
                }
            } else {
                mostrarMensaje("Por favor, completa todos los campos.");
            }
        } else {
            mostrarMensaje("Selecciona un proveedor de la tabla.");
        }
    }

    /**
     * Acción para desactivar (no eliminar) el proveedor seleccionado.
     */
    @FXML
    private void onDesactivar() {
        Proveedor seleccionado = tablaProveedores.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            boolean ok = proveedorController.desactivarProveedor(seleccionado.getId());
            if (ok) {
                mostrarMensaje("Proveedor desactivado.");
                recargarTabla();
                limpiarCampos();
            } else {
                mostrarMensaje("Error al desactivar proveedor.");
            }
        } else {
            mostrarMensaje("Selecciona un proveedor de la tabla.");
        }
    }

    /**
     * Limpia todos los campos del formulario y la selección de la tabla.
     */
    @FXML
    private void onLimpiar() {
        limpiarCampos();
    }

    /**
     * Valida que todos los campos de texto tengan datos.
     * @return true si todos los campos están completos, false si hay alguno vacío
     */
    private boolean validarCampos() {
        return !txtNombre.getText().isBlank() &&
                !txtTelefono.getText().isBlank() &&
                !txtCorreo.getText().isBlank() &&
                !txtDireccion.getText().isBlank() &&
                !txtRunt.getText().isBlank();
    }

    /**
     * Limpia los campos de texto y quita la selección en la tabla.
     */
    private void limpiarCampos() {
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtDireccion.clear();
        txtRunt.clear();
        tablaProveedores.getSelectionModel().clearSelection();
    }

    /**
     * Recarga la lista de proveedores desde la base de datos y actualiza la tabla.
     */
    private void recargarTabla() {
        listaProveedores.setAll(proveedorController.obtenerTodosProveedores());
    }

    /**
     * Muestra un mensaje informativo en un diálogo emergente.
     * @param mensaje texto a mostrar
     */
    private void mostrarMensaje(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

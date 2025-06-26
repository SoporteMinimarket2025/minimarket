package com.minimarket.app.controlador;

import com.minimarket.app.dao.ClienteDAO;
import com.minimarket.app.modelo.Cliente;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ClienteController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtDni;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtEmail;
    @FXML private DatePicker dpFechaRegistro;
    @FXML private CheckBox chkActivo;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colApellido;
    @FXML private TableColumn<Cliente, String> colDni;
    @FXML private Label lblMensaje;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ObservableList<Cliente> clientesList = FXCollections.observableArrayList();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        configurarTabla();
        cargarClientes();
        configurarListeners();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colDni.setCellValueFactory(new PropertyValueFactory<>("dni"));

        // Personalizar columna de fecha si la agregas
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteDAO.obtenerTodos();
            clientesList.setAll(clientes);
            tblClientes.setItems(clientesList);
        } catch (Exception e) {
            mostrarMensaje("Error al cargar clientes: " + e.getMessage(), "red");
        }
    }

    private void configurarListeners() {
        tblClientes.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        cargarDatosCliente(newValue);
                    }
                });
    }

    private void cargarDatosCliente(Cliente cliente) {
        txtNombre.setText(cliente.getNombre());
        txtApellido.setText(cliente.getApellido());
        txtDni.setText(cliente.getDni());
        txtTelefono.setText(cliente.getTelefono());
        txtEmail.setText(cliente.getEmail());
        dpFechaRegistro.setValue(cliente.getFechaRegistro());
        chkActivo.setSelected(cliente.isActivo());
    }

    @FXML
    private void guardarCliente() {
        if (!validarCampos()) return;

        try {
            Cliente cliente = new Cliente();
            cliente.setNombre(txtNombre.getText().trim());
            cliente.setApellido(txtApellido.getText().trim());
            cliente.setDni(txtDni.getText().trim());
            cliente.setTelefono(txtTelefono.getText().trim());
            cliente.setEmail(txtEmail.getText().trim());
            cliente.setFechaRegistro(dpFechaRegistro.getValue());
            cliente.setActivo(chkActivo.isSelected());

            if (clienteDAO.guardar(cliente)) {
                mostrarMensaje("Cliente registrado exitosamente", "green");
                limpiarCampos();
                cargarClientes();
            }
        } catch (Exception e) {
            mostrarMensaje("Error al guardar cliente: " + e.getMessage(), "red");
        }
    }

    @FXML
    private void actualizarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un cliente primero", "orange");
            return;
        }

        if (!validarCampos()) return;

        try {
            seleccionado.setNombre(txtNombre.getText().trim());
            seleccionado.setApellido(txtApellido.getText().trim());
            seleccionado.setDni(txtDni.getText().trim());
            seleccionado.setTelefono(txtTelefono.getText().trim());
            seleccionado.setEmail(txtEmail.getText().trim());
            seleccionado.setFechaRegistro(dpFechaRegistro.getValue());
            seleccionado.setActivo(chkActivo.isSelected());

            if (clienteDAO.actualizar(seleccionado)) {
                mostrarMensaje("Cliente actualizado exitosamente", "green");
                cargarClientes();
            }
        } catch (Exception e) {
            mostrarMensaje("Error al actualizar cliente: " + e.getMessage(), "red");
        }
    }

    @FXML
    private void eliminarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un cliente primero", "orange");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar eliminación");
        alert.setHeaderText("¿Eliminar cliente " + seleccionado.getNombreCompleto() + "?");
        alert.setContentText("DNI: " + seleccionado.getDni());

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (clienteDAO.eliminar(seleccionado.getId())) {
                    mostrarMensaje("Cliente eliminado", "green");
                    cargarClientes();
                    limpiarCampos();
                }
            } catch (Exception e) {
                mostrarMensaje("Error al eliminar: " + e.getMessage(), "red");
            }
        }
    }

    private boolean validarCampos() {
        if (txtNombre.getText().trim().isEmpty()) {
            mostrarMensaje("Nombre es requerido", "orange");
            return false;
        }
        if (txtDni.getText().trim().isEmpty()) {
            mostrarMensaje("DNI es requerido", "orange");
            return false;
        }
        return true;
    }

    private void limpiarCampos() {
        txtNombre.clear();
        txtApellido.clear();
        txtDni.clear();
        txtTelefono.clear();
        txtEmail.clear();
        dpFechaRegistro.setValue(LocalDate.now());
        chkActivo.setSelected(true);
        tblClientes.getSelectionModel().clearSelection();
    }

    private void mostrarMensaje(String mensaje, String color) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: " + color + ";");
    }
}
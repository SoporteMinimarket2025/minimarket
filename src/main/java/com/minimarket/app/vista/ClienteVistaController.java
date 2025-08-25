package com.minimarket.app.vista;

import com.minimarket.app.dao.ClienteDAO;
import com.minimarket.app.modelo.Cliente;
import com.minimarket.app.modelo.TipoIdentificacion;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.time.LocalDate;

public class ClienteVistaController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private ComboBox<TipoIdentificacion> cmbTipoIdentificacion;
    @FXML private TextField txtIdentificacion;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtEmail;
    @FXML private DatePicker dpFechaRegistro;
    @FXML private CheckBox chkActivo;
    @FXML private TextField txtBuscar;
    @FXML private Label lblMensaje;

    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colApellido;
    @FXML private TableColumn<Cliente, String> colTipoIdentificacion;
    @FXML private TableColumn<Cliente, String> colIdentificacion;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colEmail;

    private final ClienteDAO dao = new ClienteDAO();
    private ObservableList<Cliente> lista = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cmbTipoIdentificacion.setItems(FXCollections.observableArrayList(TipoIdentificacion.values()));
        dpFechaRegistro.setValue(LocalDate.now());

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colTipoIdentificacion.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTipoIdentificacion().getDescripcion()));
        colIdentificacion.setCellValueFactory(new PropertyValueFactory<>("identificacion"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        cargarTabla();

        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, old, nuevo) -> {
            if (nuevo != null) cargarFormulario(nuevo);
        });
    }

    private void cargarTabla() {
        try {
            lista = FXCollections.observableArrayList(dao.obtenerTodos());
            tblClientes.setItems(lista);
        } catch (SQLException e) {
            lblMensaje.setText("Error al cargar clientes: " + e.getMessage());
        }
    }

    private void cargarFormulario(Cliente c) {
        txtNombre.setText(c.getNombre());
        txtApellido.setText(c.getApellido());
        cmbTipoIdentificacion.setValue(c.getTipoIdentificacion());
        txtIdentificacion.setText(c.getIdentificacion());
        txtTelefono.setText(c.getTelefono());
        txtEmail.setText(c.getEmail());
        dpFechaRegistro.setValue(c.getFechaRegistro());
        chkActivo.setSelected(c.isActivo());
    }

    private Cliente obtenerDatosFormulario() {
        Cliente c = new Cliente();
        c.setNombre(txtNombre.getText());
        c.setApellido(txtApellido.getText());
        c.setTipoIdentificacion(cmbTipoIdentificacion.getValue());
        c.setIdentificacion(txtIdentificacion.getText());
        c.setTelefono(txtTelefono.getText());
        c.setEmail(txtEmail.getText());
        c.setFechaRegistro(dpFechaRegistro.getValue());
        c.setActivo(chkActivo.isSelected());
        return c;
    }

    @FXML
    private void guardarCliente() {
        try {
            Cliente nuevo = obtenerDatosFormulario();
            if (dao.guardar(nuevo)) {
                lblMensaje.setText("✅ Cliente guardado.");
                cargarTabla();
                limpiar();
            }
        } catch (SQLException e) {
            lblMensaje.setText("❌ Error al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void actualizarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("⚠️ Selecciona un cliente.");
            return;
        }
        try {
            Cliente actualizado = obtenerDatosFormulario();
            actualizado.setId(seleccionado.getId());
            if (dao.actualizar(actualizado)) {
                lblMensaje.setText("✅ Cliente actualizado.");
                cargarTabla();
                limpiar();
            }
        } catch (SQLException e) {
            lblMensaje.setText("❌ Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("⚠️ Selecciona un cliente.");
            return;
        }
        try {
            if (dao.eliminar(seleccionado.getId())) {
                lblMensaje.setText("✅ Cliente eliminado.");
                cargarTabla();
                limpiar();
            }
        } catch (SQLException e) {
            lblMensaje.setText("❌ Error al eliminar: " + e.getMessage());
        }
    }

    @FXML
    private void buscar() {
        try {
            String texto = txtBuscar.getText().trim();
            if (texto.isEmpty()) {
                cargarTabla();
                return;
            }
            lista = FXCollections.observableArrayList(dao.buscarPorIdentificacionONombre(texto));
            tblClientes.setItems(lista);
        } catch (SQLException e) {
            lblMensaje.setText("❌ Error al buscar: " + e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        txtNombre.clear();
        txtApellido.clear();
        cmbTipoIdentificacion.getSelectionModel().clearSelection();
        txtIdentificacion.clear();
        txtTelefono.clear();
        txtEmail.clear();
        dpFechaRegistro.setValue(LocalDate.now());
        chkActivo.setSelected(false);
        lblMensaje.setText("");
        tblClientes.getSelectionModel().clearSelection();
        txtBuscar.clear();
    }

    @FXML
    private void buscarCliente() {
        buscar();
    }

    @FXML
    private void limpiarFormulario() {
        limpiar();
    }
}

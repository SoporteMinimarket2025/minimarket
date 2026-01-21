package com.minimarket.app.vista;

import com.minimarket.app.dao.ClienteDAO;
import com.minimarket.app.modelo.Cliente;
import com.minimarket.app.modelo.TipoIdentificacion;
import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.modelo.Rol;
import com.minimarket.app.util.Sesion;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;

import java.sql.SQLException;
import java.time.LocalDate;

public class ClienteVistaController {

    // ================= CONTROLES DEL FORMULARIO =================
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

    // Contenedor del formulario (se oculta al EMPLEADO)
    @FXML private Pane formularioCliente;

    // ================= TABLA =================
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colApellido;
    @FXML private TableColumn<Cliente, String> colTipoIdentificacion;
    @FXML private TableColumn<Cliente, String> colIdentificacion;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colEmail;

    // ================= BOTONES =================
    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;

    // ================= DAO Y LISTA =================
    private final ClienteDAO dao = new ClienteDAO();
    private ObservableList<Cliente> lista = FXCollections.observableArrayList();

    // ================= INITIALIZE =================
    @FXML
    public void initialize() {

        aplicarPermisosPorRol();

        // Cargar enum en ComboBox
        cmbTipoIdentificacion.setItems(
                FXCollections.observableArrayList(TipoIdentificacion.values())
        );

        // Fecha actual por defecto
        dpFechaRegistro.setValue(LocalDate.now());

        // Configuración de columnas
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colTipoIdentificacion.setCellValueFactory(cd ->
                new SimpleStringProperty(
                        cd.getValue().getTipoIdentificacion().getDescripcion()
                )
        );
        colIdentificacion.setCellValueFactory(new PropertyValueFactory<>("identificacion"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        cargarTabla();

        // Al seleccionar fila, cargar formulario (solo ADMIN)
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, old, nuevo) -> {
            if (nuevo != null && !esEmpleado()) {
                cargarFormulario(nuevo);
            }
        });
    }

    // ================= PERMISOS =================
    private void aplicarPermisosPorRol() {
        Usuario usuario = Sesion.getUsuarioActual();
        if (usuario == null) return;

        if (usuario.getRol() == Rol.EMPLEADO) {

            // Ocultar formulario
            formularioCliente.setVisible(false);
            formularioCliente.setManaged(false);

            // Ocultar botones CRUD
            btnGuardar.setVisible(false);
            btnActualizar.setVisible(false);
            btnEliminar.setVisible(false);
        }
    }

    private boolean esEmpleado() {
        Usuario u = Sesion.getUsuarioActual();
        return u != null && u.getRol() == Rol.EMPLEADO;
    }

    // ================= CRUD =================
    private void cargarTabla() {
        try {
            lista = FXCollections.observableArrayList(dao.obtenerTodos());
            tblClientes.setItems(lista);
        } catch (SQLException e) {
            mostrarError("Error al cargar clientes: " + e.getMessage());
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
        if (esEmpleado()) {
            mostrarError("No tienes permisos para guardar.");
            return;
        }

        try {
            if (dao.guardar(obtenerDatosFormulario())) {
                mostrarExito("Cliente guardado correctamente.");
                cargarTabla();
                limpiar();
            }
        } catch (SQLException e) {
            mostrarError("Error al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void actualizarCliente() {
        if (esEmpleado()) {
            mostrarError("No tienes permisos para actualizar.");
            return;
        }

        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente.");
            return;
        }

        try {
            Cliente actualizado = obtenerDatosFormulario();
            actualizado.setId(seleccionado.getId());
            if (dao.actualizar(actualizado)) {
                mostrarExito("Cliente actualizado.");
                cargarTabla();
                limpiar();
            }
        } catch (SQLException e) {
            mostrarError("Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarCliente() {
        if (esEmpleado()) {
            mostrarError("No tienes permisos para eliminar.");
            return;
        }

        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente.");
            return;
        }

        try {
            if (dao.eliminar(seleccionado.getId())) {
                mostrarExito("Cliente eliminado.");
                cargarTabla();
                limpiar();
            }
        } catch (SQLException e) {
            mostrarError("Error al eliminar: " + e.getMessage());
        }
    }

    // ================= BÚSQUEDA =================
    @FXML
    private void buscarCliente() {
        try {
            String texto = txtBuscar.getText().trim();
            if (texto.isEmpty()) {
                cargarTabla();
                return;
            }

            lista = FXCollections.observableArrayList(
                    dao.buscarPorIdentificacionONombre(texto)
            );
            tblClientes.setItems(lista);
        } catch (SQLException e) {
            mostrarError("Error al buscar: " + e.getMessage());
        }
    }

    // ================= LIMPIEZA =================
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
        txtBuscar.clear();
        lblMensaje.setText("");
        tblClientes.getSelectionModel().clearSelection();
    }

    // ================= MENSAJES =================
    private void mostrarExito(String msg) {
        lblMensaje.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        lblMensaje.setText("✅ " + msg);
    }

    private void mostrarError(String msg) {
        lblMensaje.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        lblMensaje.setText("❌ " + msg);
    }
}

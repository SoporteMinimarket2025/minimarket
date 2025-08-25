package com.minimarket.app.vista;

import com.minimarket.app.dao.UsuarioDAO;
import com.minimarket.app.modelo.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

import java.time.LocalDate;

public class UsuarioVistaController {

    @FXML private ComboBox<TipoIdentificacion> comboTipoIdentificacion;
    @FXML private ComboBox<Rol> comboRol;

    @FXML private TextField txtIdentificacion;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private DatePicker dateFechaNacimiento;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtCorreo;

    @FXML private TableView<Usuario> tablaUsuarios;
    @FXML private TableColumn<Usuario, Integer> colId;
    @FXML private TableColumn<Usuario, String> colNombre;
    @FXML private TableColumn<Usuario, String> colApellido;
    @FXML private TableColumn<Usuario, String> colUsername;
    @FXML private TableColumn<Usuario, Rol> colRol;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private Usuario usuarioActual;

    @FXML
    public void initialize() {
        comboTipoIdentificacion.setItems(FXCollections.observableArrayList(TipoIdentificacion.values()));
        comboRol.setItems(FXCollections.observableArrayList(Rol.values()));

        comboTipoIdentificacion.getSelectionModel().selectFirst();
        comboRol.getSelectionModel().selectFirst();
        dateFechaNacimiento.setValue(LocalDate.now());

        if (tablaUsuarios != null) {
            configurarTabla();
            cargarUsuarios();
        }
    }

    public void setUsuario(Usuario usuario) {
        this.usuarioActual = usuario;

        if (usuario.getRol() != Rol.ADMIN) {
            comboRol.setDisable(true);
            comboRol.setValue(Rol.EMPLEADO);
        }
    }

    private void configurarTabla() {
        colId.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        colNombre.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombre()));
        colApellido.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getApellido()));
        colUsername.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getUsername()));
        colRol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getRol()));
    }

    @FXML
    private void cargarUsuarios() {
        ObservableList<Usuario> lista = FXCollections.observableArrayList(usuarioDAO.listarUsuarios());
        tablaUsuarios.setItems(lista);
    }

    @FXML
    private void guardarUsuario() {
        if (camposVacios()) {
            mostrarAlerta("Advertencia", "⚠️ Todos los campos deben estar llenos.", Alert.AlertType.WARNING);
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setTipoIdentificacion(comboTipoIdentificacion.getValue());
        usuario.setIdentificacion(txtIdentificacion.getText().trim());
        usuario.setNombre(txtNombre.getText().trim());
        usuario.setApellido(txtApellido.getText().trim());
        usuario.setFechaNacimiento(dateFechaNacimiento.getValue());
        usuario.setUsername(txtUsername.getText().trim());
        usuario.setPassword(txtPassword.getText().trim());
        usuario.setCorreo(txtCorreo.getText().trim());
        usuario.setRol(comboRol.getValue());

        boolean guardado = usuarioDAO.insertarUsuario(usuario);

        if (guardado) {
            mostrarAlerta("Éxito", "✅ Usuario guardado correctamente.", Alert.AlertType.INFORMATION);
            limpiarCampos();
            cargarUsuarios();
        } else {
            mostrarAlerta("Error", "❌ No se pudo guardar el usuario.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void eliminarUsuario() {
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Aviso", "Selecciona un usuario para eliminar.", Alert.AlertType.WARNING);
            return;
        }

        boolean eliminado = usuarioDAO.eliminarUsuario(seleccionado.getId());
        if (eliminado) {
            mostrarAlerta("Éxito", "Usuario eliminado correctamente.", Alert.AlertType.INFORMATION);
            cargarUsuarios();
        } else {
            mostrarAlerta("Error", "No se pudo eliminar el usuario.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelarRegistro(ActionEvent event) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Cancelar registro");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Estás seguro de que deseas cancelar el registro?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.close();
        }
    }

    private boolean camposVacios() {
        return txtIdentificacion.getText().isEmpty() ||
                txtNombre.getText().isEmpty() ||
                txtApellido.getText().isEmpty() ||
                dateFechaNacimiento.getValue() == null ||
                txtUsername.getText().isEmpty() ||
                txtPassword.getText().isEmpty() ||
                txtCorreo.getText().isEmpty();
    }

    private void mostrarAlerta(String titulo, String contenido, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }

    private void limpiarCampos() {
        txtIdentificacion.clear();
        txtNombre.clear();
        txtApellido.clear();
        dateFechaNacimiento.setValue(LocalDate.now());
        txtUsername.clear();
        txtPassword.clear();
        txtCorreo.clear();
        comboTipoIdentificacion.getSelectionModel().selectFirst();
        comboRol.getSelectionModel().selectFirst();
    }
}

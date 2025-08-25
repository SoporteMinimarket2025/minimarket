package com.minimarket.app.controlador;

import com.minimarket.app.dao.UsuarioDAO;
import com.minimarket.app.modelo.*;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

import java.time.LocalDate;

public class UsuarioController {

    @FXML
    private ComboBox<TipoIdentificacion> comboTipoIdentificacion;

    @FXML
    private ComboBox<Rol> comboRol;

    @FXML
    private TextField txtIdentificacion;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellido;
    @FXML
    private DatePicker dateFechaNacimiento;
    @FXML
    private TextField txtUsername;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private TextField txtCorreo;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    public void initialize() {
        comboTipoIdentificacion.setItems(FXCollections.observableArrayList(TipoIdentificacion.values()));
        comboRol.setItems(FXCollections.observableArrayList(Rol.values()));

        comboTipoIdentificacion.getSelectionModel().selectFirst();
        comboRol.getSelectionModel().selectFirst();
        dateFechaNacimiento.setValue(LocalDate.now());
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
        } else {
            mostrarAlerta("Error", "❌ No se pudo guardar el usuario.", Alert.AlertType.ERROR);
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
    public Usuario buscarPorIdentificacion(String identificacion) {
        return usuarioDAO.buscarPorIdentificacion(identificacion);
    }

}

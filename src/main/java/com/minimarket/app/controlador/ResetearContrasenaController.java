package com.minimarket.app.controlador;

import com.minimarket.app.dao.TokenRecuperacionDAO;
import com.minimarket.app.dao.UsuarioDAO;
import com.minimarket.app.modelo.TokenRecuperacion;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.time.LocalDateTime;

public class ResetearContrasenaController {

    @FXML
    private TextField txtToken;

    @FXML
    private PasswordField txtNuevaContrasena;

    @FXML
    private Label lblMensaje;

    private final TokenRecuperacionDAO tokenDAO = new TokenRecuperacionDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    private String tokenInicial;

    // ✅ Método para recibir el token desde otra ventana
    public void setToken(String token) {
        this.tokenInicial = token;
        if (txtToken != null) {
            txtToken.setText(token);
        }
    }

    @FXML
    private void initialize() {
        if (tokenInicial != null) {
            txtToken.setText(tokenInicial);
        }
    }

    @FXML
    private void restablecerContrasena() {
        String token = txtToken.getText().trim();
        String nuevaPassword = txtNuevaContrasena.getText().trim();

        if (token.isEmpty() || nuevaPassword.isEmpty()) {
            mostrarMensaje("⚠️ Rellena todos los campos.", "orange");
            return;
        }

        TokenRecuperacion tokenRecuperacion = tokenDAO.obtenerPorToken(token);

        if (tokenRecuperacion == null) {
            mostrarMensaje("❌ Token no válido.", "red");
            return;
        }

        if (tokenRecuperacion.getExpiracion().isBefore(LocalDateTime.now())) {
            mostrarMensaje("❌ Token expirado.", "red");
            tokenDAO.eliminarToken(token);
            return;
        }

        boolean actualizado = usuarioDAO.actualizarPasswordPorId(tokenRecuperacion.getUsuarioId(), nuevaPassword);

        if (actualizado) {
            mostrarMensaje("✅ Contraseña actualizada con éxito.", "green");
            tokenDAO.eliminarToken(token);
            txtToken.clear();
            txtNuevaContrasena.clear();

            // Volver automáticamente al login
            irAlLogin();

        } else {
            mostrarMensaje("❌ Error al actualizar la contraseña.", "red");
        }
    }

    private void mostrarMensaje(String mensaje, String color) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: " + color + ";");
    }

    @FXML
    private void irAlLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/minimarket/app/vista/LoginView.fxml"));
            Parent root = loader.load();

            Stage loginStage = new Stage();
            loginStage.setTitle("Inicio de Sesión");
            loginStage.setScene(new Scene(root));
            loginStage.setResizable(false);
            loginStage.show();

            // Cierra la ventana actual
            Stage actual = (Stage) txtToken.getScene().getWindow();
            actual.close();

        } catch (IOException e) {
            e.printStackTrace();
            mostrarMensaje("❌ No se pudo volver al login.", "red");
        }
    }
}

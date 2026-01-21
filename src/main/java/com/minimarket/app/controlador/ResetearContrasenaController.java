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

    // ---------------------------
    //  🔹 ELEMENTOS DE LA VISTA
    // ---------------------------
    @FXML
    private TextField txtToken;

    @FXML
    private PasswordField txtNuevaContrasena;

    @FXML
    private Label lblMensaje;

    // ---------------------------
    //  🔹 DAO PARA CONSULTAS
    // ---------------------------
    private final TokenRecuperacionDAO tokenDAO = new TokenRecuperacionDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // Guardará token enviado desde RecuperarCuentaController
    private String tokenInicial;

    // --------------------------------------------
    // 🔹 Se recibe el token cuando se abre la vista
    // --------------------------------------------
    public void setToken(String token) {
        this.tokenInicial = token;

        // Si ya existe el campo cargado, se muestra
        if (txtToken != null) {
            txtToken.setText(token);
        }
    }

    // ------------------------------------------------------------
    // 🔹 initialize se ejecuta cuando los elementos del FXML existen
    // ------------------------------------------------------------
    @FXML
    private void initialize() {

        // Si el token fue enviado desde RecuperarCuentaController
        if (tokenInicial != null) {
            txtToken.setText(tokenInicial);
        }
    }

    // ------------------------------------------------------
    // 🔹 Acción del botón para restablecer contraseña
    // ------------------------------------------------------
    @FXML
    private void restablecerContrasena() {

        String token = txtToken.getText().trim();
        String nuevaPassword = txtNuevaContrasena.getText().trim();

        // Validación básica
        if (token.isEmpty() || nuevaPassword.isEmpty()) {
            mostrarMensaje("⚠️ Rellena todos los campos.", "orange");
            return;
        }

        // Buscar token en la base de datos
        TokenRecuperacion tokenRecuperacion = tokenDAO.obtenerPorToken(token);

        if (tokenRecuperacion == null) {
            mostrarMensaje("❌ Código inválido.", "red");
            return;
        }

        // Validar expiración
        if (tokenRecuperacion.getExpiracion().isBefore(LocalDateTime.now())) {
            mostrarMensaje("❌ Código expirado. Solicita uno nuevo.", "red");
            tokenDAO.eliminarToken(token);
            return;
        }

        // Actualizar contraseña del usuario
        boolean actualizado = usuarioDAO.actualizarPasswordPorId(
                tokenRecuperacion.getUsuarioId(),
                nuevaPassword
        );

        if (actualizado) {
            mostrarMensaje("✅ Contraseña actualizada correctamente.", "green");

            // Eliminar token usado
            tokenDAO.eliminarToken(token);

            txtToken.clear();
            txtNuevaContrasena.clear();

            // Regresar al login
            irAlLogin();

        } else {
            mostrarMensaje("❌ Error al actualizar la contraseña.", "red");
        }
    }

    // ------------------------------------------------------
    // 🔹 Mostrar mensajes personalizados
    // ------------------------------------------------------
    private void mostrarMensaje(String mensaje, String color) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: " + color + ";");
    }

    // ------------------------------------------------------
    // 🔹 Regresar al Login
    // ------------------------------------------------------
    @FXML
    private void irAlLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/minimarket/app/vista/loginview.fxml")
            );
            Parent root = loader.load();

            Stage loginStage = new Stage();
            loginStage.setTitle("Inicio de Sesión - Minimarket");
            loginStage.setScene(new Scene(root));
            loginStage.setResizable(false);
            loginStage.show();

            // Cerrar la ventana actual
            Stage actual = (Stage) txtToken.getScene().getWindow();
            actual.close();

        } catch (IOException e) {
            e.printStackTrace();
            mostrarMensaje("❌ Error al volver al login.", "red");
        }
    }
}

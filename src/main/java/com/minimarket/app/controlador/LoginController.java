package com.minimarket.app.controlador;

import com.minimarket.app.dao.LoginDAO;
import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.util.Sesion;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblMensaje;

    private final LoginDAO loginDAO = new LoginDAO();

    @FXML
    void iniciarSesion(ActionEvent event) {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblMensaje.setTextFill(Color.RED);
            lblMensaje.setText("⚠️ Por favor, completa todos los campos.");
            return;
        }

        Usuario usuario = loginDAO.validarLogin(username, password);

        if (usuario != null) {
            // ✅ Guardar usuario en la sesión
            Sesion.setUsuarioActual(usuario);

            lblMensaje.setTextFill(Color.GREEN);
            lblMensaje.setText("✅ Bienvenido, " + usuario.getNombre() + " (" + usuario.getRol() + ")");

            try {
                String vista = usuario.getRol().name().equals("ADMIN")
                        ? "/com/minimarket/app/vista/menu_admin.fxml"
                        : "/com/minimarket/app/vista/menu_empleado.fxml";

                FXMLLoader loader = new FXMLLoader(getClass().getResource(vista));
                Parent root = loader.load();

                Stage menuStage = new Stage();
                menuStage.setTitle("Menú Principal - " + usuario.getRol().name());
                menuStage.setScene(new Scene(root));
                menuStage.setResizable(false);
                menuStage.show();

                // ✅ Cerrar ventana de login después de abrir el menú
                Stage loginStage = (Stage) txtUsername.getScene().getWindow();
                loginStage.close();

            } catch (IOException e) {
                e.printStackTrace();
                lblMensaje.setTextFill(Color.RED);
                lblMensaje.setText("❌ Error al cargar el menú.");
            }

        } else {
            lblMensaje.setTextFill(Color.RED);
            lblMensaje.setText("❌ Usuario o contraseña incorrectos.");
        }
    }

    @FXML
    void recuperarContrasena(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/minimarket/app/vista/recuperar.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Recuperar Contraseña");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            lblMensaje.setTextFill(Color.RED);
            lblMensaje.setText("❌ No se pudo abrir la ventana de recuperación.");
        }
    }
}

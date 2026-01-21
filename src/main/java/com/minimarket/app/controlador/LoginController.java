package com.minimarket.app.controlador;

import com.minimarket.app.dao.LoginDAO;
import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.util.Sesion;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    // =========================
    // COMPONENTES DEL FXML
    // =========================
    @FXML private ImageView imgLogo;       // Imagen del logo
    @FXML private TextField txtUsuario;    // Campo para usuario
    @FXML private PasswordField txtClave;  // Campo para contraseña
    @FXML private Label lblMensaje;        // Etiqueta para mostrar mensajes (errores, alertas)

    // =========================
    // DAO PARA LA AUTENTICACIÓN
    // =========================
    private final LoginDAO loginDAO = new LoginDAO();

    // =========================
    // MÉTODO DE INICIALIZACIÓN DEL CONTROLADOR
    // =========================
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Cargar imagen del logo desde recursos
        try {
            Image logo = new Image(
                    Objects.requireNonNull(
                            getClass().getResource("/images/logo.png")  // Ruta del logo en resources
                    ).toExternalForm()
            );
            imgLogo.setImage(logo);
        } catch (Exception e) {
            System.out.println("❌ No se pudo cargar el logo desde /images/logo.png");
        }

        // Colocar el foco en el campo usuario al iniciar la vista
        Platform.runLater(() -> txtUsuario.requestFocus());
    }

    // =========================
    // MÉTODO PARA INICIAR SESIÓN
    // =========================
    @FXML
    void onLogin() {
        // Obtener usuario y clave ingresados, quitando espacios al inicio y final
        String username = txtUsuario.getText().trim();
        String password = txtClave.getText().trim();

        // Validar que no estén vacíos los campos
        if (username.isEmpty() || password.isEmpty()) {
            mostrarMensaje("⚠️ Completa todos los campos.", "red");
            return;
        }

        // Validar credenciales consultando la base de datos
        Usuario usuario = loginDAO.validarLogin(username, password);

        if (usuario == null) {
            // Si no hay usuario válido, mostrar mensaje de error
            mostrarMensaje("❌ Usuario o contraseña incorrectos.", "red");
            return;
        }

        try {
            // Guardar el usuario actual en sesión (clase Singleton Sesion)
            Sesion.setUsuarioActual(usuario);

            // Definir la vista que se cargará según el rol del usuario
            String vista = usuario.getRol().name().equals("ADMIN")
                    ? "/com/minimarket/app/vista/menu_admin.fxml"      // Vista para ADMIN
                    : "/com/minimarket/app/vista/menu_empleado.fxml";  // Vista para EMPLEADO

            // Cargar la vista correspondiente
            FXMLLoader loader = new FXMLLoader(getClass().getResource(vista));
            Parent root = loader.load();

            // Crear la escena con tamaño profesional (ancho x alto)
            Scene scene = new Scene(root, 1400, 800
            );

            // Seleccionar y aplicar el CSS según el rol
            String cssPath = usuario.getRol().name().equals("ADMIN")
                    ? "/estilos/menu-admin.css"
                    : "/estilos/menu-empleado.css";

            URL cssURL = getClass().getResource(cssPath);
            if (cssURL != null) {
                scene.getStylesheets().add(cssURL.toExternalForm());
            } else {
                System.err.println("❌ No se encontró el CSS: " + cssPath);
            }

            // Crear la ventana principal y configurar
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Menú Principal - " + usuario.getNombre());
            stage.setResizable(false);   // Ventana con tamaño fijo
            stage.centerOnScreen();      // Centrar ventana en pantalla
            stage.show();

            // Cerrar ventana actual de login para liberar recursos
            ((Stage) txtUsuario.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarMensaje("❌ Error al cargar el menú principal.", "red");
        }
    }

    // =========================
    // MÉTODO PARA ABRIR MANUAL DE USUARIO (PDF)
    // =========================
    @FXML
    void abrirManualPDF() {
        try {
            // Ruta dentro del JAR o resources
            String ruta = "/manual/manual.pdf";

            // Abrir el archivo PDF desde recursos como stream
            InputStream pdfStream = getClass().getResourceAsStream(ruta);

            if (pdfStream == null) {
                mostrarMensaje("❌ No se encontró el manual.", "red");
                return;
            }

            // Crear archivo temporal para abrir con la aplicación predeterminada del sistema
            File temp = File.createTempFile("manual_usuario", ".pdf");
            Files.copy(pdfStream, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);

            // Abrir archivo con el programa predeterminado (Adobe Reader, etc.)
            Desktop.getDesktop().open(temp);

        } catch (Exception e) {
            mostrarMensaje("❌ Error al abrir el manual.", "red");
        }
    }

    // =========================
    // MÉTODO PARA ABRIR VENTANA DE RECUPERACIÓN DE CONTRASEÑA
    // =========================
    @FXML
    void recuperarContrasena() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/minimarket/app/vista/recuperar.fxml")
            );
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root, 600, 420));
            stage.setResizable(false);
            stage.setTitle("Recuperar contraseña");
            stage.centerOnScreen();
            stage.show();

        } catch (Exception e) {
            mostrarMensaje("❌ No se pudo abrir la recuperación.", "red");
        }
    }

    // =========================
    // MÉTODO AUXILIAR PARA MOSTRAR MENSAJES AL USUARIO
    // =========================
    private void mostrarMensaje(String mensaje, String color) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: " + color + ";");
    }
}

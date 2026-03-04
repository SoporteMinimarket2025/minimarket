package com.minimarket.app.controlador;

import com.minimarket.app.dao.LoginDAO;
import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.util.Sesion;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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
import javafx.util.Duration;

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
    @FXML private ImageView imgLogo;     // Imagen del logo
    @FXML private ImageView imgSlider;   // Imagen del slider de fondo
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtClave;
    @FXML private Label lblMensaje;

    // =========================
    // DAO PARA VALIDAR LOGIN
    // =========================
    private final LoginDAO loginDAO = new LoginDAO();

    // =========================
    // VARIABLES PARA EL SLIDER
    // =========================
    private int index = 0;  // Controla qué imagen se está mostrando

    // Rutas de las imágenes (deben estar en resources/images)
    private final String[] imagenes = {
            "/images/super1.jpg",
            "/images/super2.jpg",
            "/images/super3.jpg"
    };

    // =========================
    // MÉTODO QUE SE EJECUTA AL INICIAR LA VISTA
    // =========================
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // =========================
        // CARGAR LOGO
        // =========================
        try {
            Image logo = new Image(
                    Objects.requireNonNull(
                            getClass().getResource("/images/logo.png")
                    ).toExternalForm()
            );
            imgLogo.setImage(logo);
        } catch (Exception e) {
            System.out.println("❌ No se pudo cargar el logo.");
        }

        // =========================
        // CARGAR PRIMERA IMAGEN DEL SLIDER
        // =========================
        try {
            Image primera = new Image(
                    Objects.requireNonNull(
                            getClass().getResource(imagenes[0])
                    ).toExternalForm()
            );
            imgSlider.setImage(primera);
        } catch (Exception e) {
            System.out.println("❌ No se pudo cargar la imagen inicial del slider.");
        }

        // Iniciar animación automática del slider
        iniciarSlider();

        // Colocar foco en el campo usuario
        Platform.runLater(() -> txtUsuario.requestFocus());
    }

    // =========================
    // MÉTODO QUE CONTROLA EL SLIDER AUTOMÁTICO
    // =========================
    private void iniciarSlider() {

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(5), event -> {

                    // Cambiar índice circularmente
                    index = (index + 1) % imagenes.length;

                    // Cargar nueva imagen
                    Image imagen = new Image(
                            Objects.requireNonNull(
                                    getClass().getResource(imagenes[index])
                            ).toExternalForm()
                    );

                    imgSlider.setImage(imagen);
                })
        );

        timeline.setCycleCount(Animation.INDEFINITE); // Repetir siempre
        timeline.play();
    }

    // =========================
    // MÉTODO PARA INICIAR SESIÓN
    // =========================
    @FXML
    void onLogin() {

        String username = txtUsuario.getText().trim();
        String password = txtClave.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            mostrarMensaje("⚠️ Completa todos los campos.", "red");
            return;
        }

        Usuario usuario = loginDAO.validarLogin(username, password);

        if (usuario == null) {
            mostrarMensaje("❌ Usuario o contraseña incorrectos.", "red");
            return;
        }

        try {
            // Guardar usuario en sesión
            Sesion.setUsuarioActual(usuario);

            // Seleccionar vista según rol
            String vista = usuario.getRol().name().equals("ADMIN")
                    ? "/com/minimarket/app/vista/menu_admin.fxml"
                    : "/com/minimarket/app/vista/menu_empleado.fxml";

            FXMLLoader loader = new FXMLLoader(getClass().getResource(vista));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1400, 800);

            // Aplicar CSS según rol
            String cssPath = usuario.getRol().name().equals("ADMIN")
                    ? "/estilos/menu-admin.css"
                    : "/estilos/menu-empleado.css";

            URL cssURL = getClass().getResource(cssPath);
            if (cssURL != null) {
                scene.getStylesheets().add(cssURL.toExternalForm());
            }

            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Menú Principal - " + usuario.getNombre());
            stage.setResizable(false);
            stage.centerOnScreen();
            stage.show();

            // Cerrar login
            ((Stage) txtUsuario.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarMensaje("❌ Error al cargar el menú principal.", "red");
        }
    }

    // =========================
    // ABRIR MANUAL PDF
    // =========================
    @FXML
    void abrirManualPDF() {
        try {
            InputStream pdfStream = getClass().getResourceAsStream("/manual/manual.pdf");

            if (pdfStream == null) {
                mostrarMensaje("❌ No se encontró el manual.", "red");
                return;
            }

            File temp = File.createTempFile("manual_usuario", ".pdf");
            Files.copy(pdfStream, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);

            Desktop.getDesktop().open(temp);

        } catch (Exception e) {
            mostrarMensaje("❌ Error al abrir el manual.", "red");
        }
    }

    // =========================
    // RECUPERAR CONTRASEÑA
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
    // MÉTODO PARA MOSTRAR MENSAJES
    // =========================
    private void mostrarMensaje(String mensaje, String color) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: " + color + ";");
    }
}
package com.minimarket.app.controlador;

import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.util.Sesion;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.scene.Scene;

import java.io.IOException;

public class MenuEmpleadoController {

    @FXML
    private Label lblBienvenida;

    @FXML
    private StackPane contenidoPrincipal;

    /**
     * Se ejecuta al cargar la vista.
     * Configura la bienvenida y abre el dashboard automáticamente.
     */
    @FXML
    public void initialize() {
        Usuario usuario = Sesion.getUsuarioActual();

        if (usuario != null) {
            lblBienvenida.setText("Bienvenido, "
                    + usuario.getNombre().toUpperCase()
                    + " (EMPLEADO)");
        }

        // Cargar automáticamente el dashboard para empleado
        abrirDashboard();
    }

    // ========================
    //  MÉTODOS PARA ABRIR MÓDULOS
    // ========================

    @FXML
    public void abrirDashboard() {
        cargarModulo("/com/minimarket/app/vista/dashboard.fxml");
    }

    @FXML
    private void abrirClientes() {
        cargarModulo("/com/minimarket/app/vista/cliente.fxml");
    }

    @FXML
    private void abrirInventario() {
        cargarModulo("/com/minimarket/app/vista/inventario.fxml");
    }

    @FXML
    private void abrirVentas() {
        cargarModulo("/com/minimarket/app/vista/venta.fxml");
    }

    @FXML
    private void abrirDevoluciones() {
        cargarModulo("/com/minimarket/app/vista/devoluciones.fxml");
    }

    // ========================
    //      CERRAR SESIÓN
    // ========================

    @FXML
    private void cerrarSesion() {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Cerrar sesión");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Deseas cerrar sesión?");

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {

            // limpiar sesión
            Sesion.cerrarSesion();

            // cerrar ventana actual
            Stage stage = (Stage) lblBienvenida.getScene().getWindow();
            stage.close();

            // regresar al login
            try {
                FXMLLoader loader = new FXMLLoader(getClass()
                        .getResource("/com/minimarket/app/vista/loginview.fxml"));

                Stage loginStage = new Stage();
                loginStage.setScene(new Scene(loader.load()));
                loginStage.setTitle("Iniciar Sesión");
                loginStage.centerOnScreen();
                loginStage.show();

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // ========================
    //   MÉTODO PARA CARGAR MÓDULOS
    // ========================

    /**
     * Carga cualquier módulo dentro del StackPane "contenidoPrincipal".
     * Funciona para todas las vistas de empleado.
     */
    private void cargarModulo(String rutaFXML) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFXML));
            Node node = loader.load();

            contenidoPrincipal.getChildren().setAll(node);

        } catch (IOException e) {
            e.printStackTrace();
            mostrarError("No se pudo cargar el módulo: " + rutaFXML);
        }
    }

    // ========================
    //      ALERTAS ÚTILES
    // ========================

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje, ButtonType.OK);
        alerta.setHeaderText("Error");
        alerta.show();
    }
}

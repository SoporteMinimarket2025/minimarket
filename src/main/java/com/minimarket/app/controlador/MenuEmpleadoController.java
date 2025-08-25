package com.minimarket.app.controlador;

import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.util.Sesion;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class MenuEmpleadoController {

    @FXML
    private Label lblBienvenida;

    @FXML
    public void initialize() {
        Usuario usuario = Sesion.getUsuarioActual();
        lblBienvenida.setText("Bienvenido, " + usuario.getNombre().toUpperCase() + " (EMPLEADO)");
    }

    @FXML
    private void abrirClientes(ActionEvent event) {
        abrirVentana("/com/minimarket/app/vista/cliente.fxml", "Clientes");
    }

    @FXML
    private void abrirVentas(ActionEvent event) {
        abrirVentana("/com/minimarket/app/vista/venta" +
                ".fxml", "Ventas");
    }

    @FXML
    private void abrirDevoluciones(ActionEvent event) {
        abrirVentana("/com/minimarket/app/vista/devoluciones.fxml", "Devoluciones");
    }

    @FXML
    private void abrirInventario(ActionEvent event) {
        abrirVentana("/com/minimarket/app/vista/inventario.fxml", "Inventario");
    }

    @FXML
    private void cerrarSesion(ActionEvent event) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Cerrar sesión");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Deseas cerrar sesión?");

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Sesion.cerrarSesion();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.close();
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/minimarket/app/vista/loginview.fxml"));
                Parent root = loader.load();
                Stage loginStage = new Stage();
                loginStage.setTitle("Iniciar Sesión");
                loginStage.setScene(new Scene(root));
                loginStage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void abrirVentana(String rutaFXML, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFXML));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir: " + titulo);
        }
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }
}

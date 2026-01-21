package com.minimarket.app.controlador;

import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.util.BackupService;
import com.minimarket.app.util.Sesion;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class MenuAdminController {

    // ===================== TOP BAR =====================
    @FXML private Label lblBienvenida;

    // ===================== CONTENIDO CENTRAL =====================
    @FXML private StackPane contenidoPrincipal;

    // ===================== SUBMENÚS =====================
    @FXML private VBox submenuInventario;
    @FXML private VBox submenuCuentas;

    // ===================== BOTONES PRINCIPALES =====================
    @FXML private Button btnDashboard;
    @FXML private Button btnUsuarios;
    @FXML private Button btnClientes;
    @FXML private Button btnInventario;
    @FXML private Button btnVentas;
    @FXML private Button btnDevoluciones;
    @FXML private Button btnCuentas;
    @FXML private Button btnCerrarSesion;

    // ===================== BOTONES SUBMENÚ INVENTARIO =====================
    @FXML private Button btnSubProductos;
    @FXML private Button btnSubCategorias;
    @FXML private Button btnSubProveedores;

    // ===================== BOTONES SUBMENÚ CUENTAS =====================
    @FXML private Button btnSubCuentas;
    @FXML private Button btnSubMovimientosCuenta;

    // ===================== BOTÓN ACTIVO =====================
    private Button botonActivo;

    // ===================== INICIALIZACIÓN =====================
    @FXML
    public void initialize() {

        Usuario usuario = Sesion.getUsuarioActual();
        if (usuario != null) {
            lblBienvenida.setText(
                    "Bienvenido, " + usuario.getNombre().toUpperCase() + " (ADMIN)"
            );
        }

        cerrarSubmenus();
        abrirDashboard();
    }

    // ===================== ANIMACIÓN DE VISTAS =====================
    private void animarNodo(Node nodo) {
        nodo.setOpacity(0);

        FadeTransition fade = new FadeTransition(Duration.millis(250), nodo);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(250), nodo);
        slide.setFromX(20);
        slide.setToX(0);

        fade.play();
        slide.play();
    }

    // ===================== CARGAR VISTAS =====================
    private void cargarModulo(String rutaFXML) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFXML));
            Node vista = loader.load();
            contenidoPrincipal.getChildren().setAll(vista);
            animarNodo(vista);
        } catch (IOException e) {
            mostrarError("No se pudo cargar el módulo:\n" + rutaFXML);
            e.printStackTrace();
        }
    }

    // ===================== ALERTA ERROR =====================
    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR, mensaje, ButtonType.OK);
        alert.setHeaderText("Error");
        alert.show();
    }

    // ===================== SUBMENÚS =====================
    private void cerrarSubmenus() {
        submenuInventario.setVisible(false);
        submenuInventario.setManaged(false);

        submenuCuentas.setVisible(false);
        submenuCuentas.setManaged(false);
    }

    @FXML
    private void toggleSubmenuInventario() {
        boolean abierto = submenuInventario.isVisible();
        cerrarSubmenus();
        submenuInventario.setManaged(!abierto);
        submenuInventario.setVisible(!abierto);
    }

    @FXML
    private void toggleSubmenuCuentas() {
        boolean abierto = submenuCuentas.isVisible();
        cerrarSubmenus();
        submenuCuentas.setManaged(!abierto);
        submenuCuentas.setVisible(!abierto);
    }

    // ===================== BOTÓN ACTIVO =====================
    private void setActiveButton(Button btn) {
        if (botonActivo != null) {
            botonActivo.getStyleClass().remove("active");
        }
        botonActivo = btn;
        if (btn != null && !btn.getStyleClass().contains("active")) {
            btn.getStyleClass().add("active");
        }
    }

    // ===================== INVENTARIO =====================
    @FXML
    private void btnInventarioClick() {
        if (submenuInventario.isVisible()) {
            abrirInventario();
        } else {
            toggleSubmenuInventario();
        }
    }

    // ===================== NAVEGACIÓN PRINCIPAL =====================
    @FXML
    private void abrirDashboard() {
        setActiveButton(btnDashboard);
        cargarModulo("/com/minimarket/app/vista/dashboard.fxml");
        cerrarSubmenus();
    }

    @FXML
    private void abrirUsuarios() {
        setActiveButton(btnUsuarios);
        cargarModulo("/com/minimarket/app/vista/usuario.fxml");
        cerrarSubmenus();
    }

    @FXML
    private void abrirClientes() {
        setActiveButton(btnClientes);
        cargarModulo("/com/minimarket/app/vista/cliente.fxml");
        cerrarSubmenus();
    }

    @FXML
    private void abrirVentas() {
        setActiveButton(btnVentas);
        cargarModulo("/com/minimarket/app/vista/venta.fxml");
        cerrarSubmenus();
    }

    @FXML
    private void abrirDevoluciones() {
        setActiveButton(btnDevoluciones);
        cargarModulo("/com/minimarket/app/vista/devoluciones.fxml");
        cerrarSubmenus();
    }

    @FXML
    private void abrirInventario() {
        setActiveButton(btnInventario);
        cargarModulo("/com/minimarket/app/vista/inventario.fxml");
        cerrarSubmenus();
    }

    // ===================== SUBMÓDULOS INVENTARIO =====================
    @FXML
    private void abrirSubProductos() {
        setActiveButton(btnSubProductos);
        cargarModulo("/com/minimarket/app/vista/productos.fxml");
        cerrarSubmenus();
    }

    @FXML
    private void abrirSubCategorias() {
        setActiveButton(btnSubCategorias);
        cargarModulo("/com/minimarket/app/vista/categoria.fxml");
        cerrarSubmenus();
    }

    @FXML
    private void abrirSubProveedores() {
        setActiveButton(btnSubProveedores);
        cargarModulo("/com/minimarket/app/vista/proveedor.fxml");
        cerrarSubmenus();
    }

    // ===================== SUBMÓDULOS CUENTAS =====================
    @FXML
    private void abrirSubCuentas() {
        setActiveButton(btnSubCuentas);
        cargarModulo("/com/minimarket/app/vista/cuenta.fxml");
        cerrarSubmenus();
    }

    @FXML
    private void abrirSubMovimientosCuenta() {
        setActiveButton(btnSubMovimientosCuenta);
        cargarModulo("/com/minimarket/app/vista/movimientocuenta.fxml");
        cerrarSubmenus();
    }

    // ===================== BACKUP BASE DE DATOS =====================
    @FXML
    private void onBackup() {

        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Deseas realizar un respaldo completo del sistema?\n\n" +
                        "Se guardará una copia de seguridad de la base de datos.",
                ButtonType.YES,
                ButtonType.NO
        );

        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {

            boolean resultado = BackupService.realizarBackup();

            if (resultado) {
                new Alert(
                        Alert.AlertType.INFORMATION,
                        "✅ Backup realizado correctamente.\n\n" +
                                "Ubicación:\nC:\\Minimarket\\backups"
                ).show();
            } else {
                new Alert(
                        Alert.AlertType.ERROR,
                        "❌ Error al realizar el backup.\n" +
                                "Verifica que MySQL esté instalado."
                ).show();
            }
        }
    }

    // ===================== CERRAR SESIÓN =====================
    @FXML
    private void onCerrarSesion() {

        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Deseas cerrar sesión?",
                ButtonType.YES,
                ButtonType.NO
        );

        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {

            Sesion.cerrarSesion();

            Stage stage = (Stage) lblBienvenida.getScene().getWindow();
            stage.close();

            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/com/minimarket/app/vista/loginview.fxml")
                );

                Stage loginStage = new Stage();
                loginStage.setScene(new javafx.scene.Scene(loader.load()));
                loginStage.setTitle("Iniciar Sesión");
                loginStage.centerOnScreen();
                loginStage.show();

            } catch (IOException e) {
                mostrarError("No se pudo abrir el login.");
            }
        }
    }
}

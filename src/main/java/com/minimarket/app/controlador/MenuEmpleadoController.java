package com.minimarket.app.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MenuEmpleadoController {

    @FXML
    private Label lblBienvenida;

    @FXML
    public void initialize() {
        lblBienvenida.setText("Bienvenido EMPLEADO");
    }

    // Aquí puedes agregar otros métodos como abrirVentas(), abrirInventario(), etc.
}

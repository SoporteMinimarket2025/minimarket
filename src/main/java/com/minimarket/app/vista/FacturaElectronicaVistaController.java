package com.minimarket.app.vista;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.dao.FacturaElectronicaDAO;
import com.minimarket.app.modelo.FacturaElectronica;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.SQLException;

public class FacturaElectronicaVistaController {

    @FXML private TextField txtIdFactura;
    @FXML private TextField txtCodigoAutorizacion;

    @FXML private TableView<FacturaElectronica> tablaFacturasElectronicas;
    @FXML private TableColumn<FacturaElectronica, Integer> colIdFacturaElectronica;
    @FXML private TableColumn<FacturaElectronica, Integer> colIdFactura;
    @FXML private TableColumn<FacturaElectronica, String> colCodigoAutorizacion;

    private FacturaElectronicaDAO dao;
    private ObservableList<FacturaElectronica> lista;

    @FXML
    public void initialize() {
        try {
            Connection conn = ConexionDB.obtenerConexion();
            dao = new FacturaElectronicaDAO(conn);

            configurarColumnas();
            cargarTabla();

            tablaFacturasElectronicas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, nuevaSel) -> {
                if (nuevaSel != null) {
                    txtIdFactura.setText(String.valueOf(nuevaSel.getIdFactura()));
                    txtCodigoAutorizacion.setText(nuevaSel.getCodigoAutorizacion());
                }
            });

        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo inicializar: " + e.getMessage());
        }
    }

    private void configurarColumnas() {
        colIdFacturaElectronica.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getIdFacturaElectronica()).asObject());
        colIdFactura.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getIdFactura()).asObject());
        colCodigoAutorizacion.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCodigoAutorizacion()));
    }

    private void cargarTabla() {
        try {
            lista = FXCollections.observableArrayList(dao.obtenerTodas());
            tablaFacturasElectronicas.setItems(lista);
        } catch (SQLException e) {
            mostrarAlerta("Error", "No se pudieron cargar las facturas: " + e.getMessage());
        }
    }

    @FXML
    private void onAgregar() {
        try {
            int idFactura = Integer.parseInt(txtIdFactura.getText().trim());
            String codigo = txtCodigoAutorizacion.getText().trim();

            if (codigo.isEmpty()) {
                mostrarAlerta("Validación", "El código de autorización no puede estar vacío.");
                return;
            }

            FacturaElectronica fe = new FacturaElectronica(0, idFactura, codigo);

            if (dao.agregar(fe)) {
                cargarTabla();
                limpiar();
                mostrarAlerta("Éxito", "Factura electrónica agregada.");
            } else {
                mostrarAlerta("Error", "No se pudo agregar.");
            }
        } catch (Exception e) {
            mostrarAlerta("Error", "Datos inválidos: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        FacturaElectronica seleccionada = tablaFacturasElectronicas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            try {
                int idFactura = Integer.parseInt(txtIdFactura.getText().trim());
                String codigo = txtCodigoAutorizacion.getText().trim();

                seleccionada.setIdFactura(idFactura);
                seleccionada.setCodigoAutorizacion(codigo);

                if (dao.actualizar(seleccionada)) {
                    cargarTabla();
                    limpiar();
                    mostrarAlerta("Éxito", "Factura actualizada.");
                } else {
                    mostrarAlerta("Error", "No se pudo actualizar.");
                }
            } catch (Exception e) {
                mostrarAlerta("Error", "Datos inválidos: " + e.getMessage());
            }
        } else {
            mostrarAlerta("Aviso", "Selecciona una factura para actualizar.");
        }
    }

    @FXML
    private void onEliminar() {
        FacturaElectronica seleccionada = tablaFacturasElectronicas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            try {
                if (dao.eliminar(seleccionada.getIdFacturaElectronica())) {
                    lista.remove(seleccionada);
                    limpiar();
                    mostrarAlerta("Éxito", "Factura eliminada.");
                } else {
                    mostrarAlerta("Error", "No se pudo eliminar.");
                }
            } catch (SQLException e) {
                mostrarAlerta("Error", "Error al eliminar: " + e.getMessage());
            }
        } else {
            mostrarAlerta("Aviso", "Selecciona una factura para eliminar.");
        }
    }

    @FXML
    private void onLimpiar() {
        limpiar();
    }

    private void limpiar() {
        txtIdFactura.clear();
        txtCodigoAutorizacion.clear();
        tablaFacturasElectronicas.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

package com.minimarket.app.vista;

import com.minimarket.app.controlador.FacturaDetalleController;
import com.minimarket.app.modelo.FacturaDetalle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class FacturaDetalleVistaController {

    @FXML private TableView<FacturaDetalle> tablaDetalles;
    @FXML private TableColumn<FacturaDetalle, Integer> colIdDetalle;
    @FXML private TableColumn<FacturaDetalle, Integer> colIdProducto;
    @FXML private TableColumn<FacturaDetalle, String> colNombreProducto;
    @FXML private TableColumn<FacturaDetalle, Integer> colCantidad;
    @FXML private TableColumn<FacturaDetalle, Double> colPrecioUnitario;
    @FXML private TableColumn<FacturaDetalle, Double> colSubtotal;

    @FXML private TextField txtIdDetalle;
    @FXML private TextField txtIdProducto;
    @FXML private TextField txtNombreProducto;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtPrecioUnitario;

    private final FacturaDetalleController controlador = new FacturaDetalleController();
    private final ObservableList<FacturaDetalle> listaDetalles = FXCollections.observableArrayList();

    private int idFactura;  // Asignado desde vista principal

    @FXML
    public void initialize() {
        configurarTabla();

        tablaDetalles.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                mostrarDetalleSeleccionado(newSel);
            }
        });
    }

    private void configurarTabla() {
        colIdDetalle.setCellValueFactory(new PropertyValueFactory<>("idDetalle"));
        colIdProducto.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        colNombreProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));  // Si agregas este campo en FacturaDetalle
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecioUnitario.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        tablaDetalles.setItems(listaDetalles);
    }

    // Para cargar los detalles cuando tengas el idFactura
    public void setIdFactura(int idFactura) {
        this.idFactura = idFactura;
        cargarDetallesFactura();
    }

    private void cargarDetallesFactura() {
        List<FacturaDetalle> detalles = controlador.obtenerDetallesPorFactura(idFactura);
        listaDetalles.setAll(detalles);
    }

    private void mostrarDetalleSeleccionado(FacturaDetalle detalle) {
        txtIdDetalle.setText(String.valueOf(detalle.getIdDetalle()));
        txtIdProducto.setText(String.valueOf(detalle.getIdProducto()));
        txtNombreProducto.setText(detalle.getNombreProducto() != null ? detalle.getNombreProducto() : "");
        txtCantidad.setText(String.valueOf(detalle.getCantidad()));
        txtPrecioUnitario.setText(String.valueOf(detalle.getPrecioUnitario()));
    }

    @FXML
    private void onAgregar(ActionEvent event) {
        try {
            FacturaDetalle detalle = new FacturaDetalle();
            detalle.setIdFactura(idFactura);
            detalle.setIdProducto(Integer.parseInt(txtIdProducto.getText()));
            detalle.setCantidad(Integer.parseInt(txtCantidad.getText()));
            detalle.setPrecioUnitario(Double.parseDouble(txtPrecioUnitario.getText()));

            boolean exito = controlador.agregarDetalle(detalle);
            if (exito) {
                mostrarAlerta("Éxito", "Detalle agregado correctamente.", Alert.AlertType.INFORMATION);
                cargarDetallesFactura();
                limpiarCampos();
            } else {
                mostrarAlerta("Error", "No se pudo agregar el detalle.", Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            mostrarAlerta("Error", "Datos inválidos: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onActualizar(ActionEvent event) {
        try {
            FacturaDetalle detalle = new FacturaDetalle();
            detalle.setIdDetalle(Integer.parseInt(txtIdDetalle.getText()));
            detalle.setIdFactura(idFactura);
            detalle.setIdProducto(Integer.parseInt(txtIdProducto.getText()));
            detalle.setCantidad(Integer.parseInt(txtCantidad.getText()));
            detalle.setPrecioUnitario(Double.parseDouble(txtPrecioUnitario.getText()));

            boolean exito = controlador.actualizarDetalle(detalle);
            if (exito) {
                mostrarAlerta("Éxito", "Detalle actualizado correctamente.", Alert.AlertType.INFORMATION);
                cargarDetallesFactura();
                limpiarCampos();
            } else {
                mostrarAlerta("Error", "No se pudo actualizar el detalle.", Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            mostrarAlerta("Error", "Datos inválidos: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onEliminar(ActionEvent event) {
        try {
            int idDetalle = Integer.parseInt(txtIdDetalle.getText());
            boolean exito = controlador.eliminarDetalle(idDetalle);
            if (exito) {
                mostrarAlerta("Éxito", "Detalle eliminado correctamente.", Alert.AlertType.INFORMATION);
                cargarDetallesFactura();
                limpiarCampos();
            } else {
                mostrarAlerta("Error", "No se pudo eliminar el detalle.", Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            mostrarAlerta("Error", "Seleccione un detalle válido.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onLimpiar(ActionEvent event) {
        limpiarCampos();
    }

    private void limpiarCampos() {
        txtIdDetalle.clear();
        txtIdProducto.clear();
        txtNombreProducto.clear();
        txtCantidad.clear();
        txtPrecioUnitario.clear();
        tablaDetalles.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

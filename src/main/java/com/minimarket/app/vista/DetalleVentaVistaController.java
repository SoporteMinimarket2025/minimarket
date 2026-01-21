package com.minimarket.app.vista;

import com.minimarket.app.dao.DetalleVentaDAO;
import com.minimarket.app.modelo.DetalleVenta;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.util.List;

public class DetalleVentaVistaController {

    @FXML private TextField txtIdVenta;
    @FXML private TextField txtIdProducto;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtPrecioUnitario;

    @FXML private TableView<DetalleVenta> tablaDetalles;
    @FXML private TableColumn<DetalleVenta, Integer> colIdDetalle;
    @FXML private TableColumn<DetalleVenta, Integer> colIdVenta;
    @FXML private TableColumn<DetalleVenta, Integer> colIdProducto;
    @FXML private TableColumn<DetalleVenta, Integer> colCantidad;
    @FXML private TableColumn<DetalleVenta, BigDecimal> colPrecioUnitario;
    @FXML private TableColumn<DetalleVenta, BigDecimal> colSubtotal;

    private final DetalleVentaDAO detalleDAO = new DetalleVentaDAO();
    private final ObservableList<DetalleVenta> listaDetalles = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colIdDetalle.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getIdDetalle()).asObject());
        colIdVenta.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getVentaId()).asObject());
        colIdProducto.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getProductoId()).asObject());
        colCantidad.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getCantidad()).asObject());
        colPrecioUnitario.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getPrecioUnitario()));
        colSubtotal.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getSubtotal()));

        tablaDetalles.setItems(listaDetalles);
    }

    @FXML
    private void buscarDetallesPorVenta() {
        try {
            int idVenta = Integer.parseInt(txtIdVenta.getText());
            List<DetalleVenta> detalles = detalleDAO.obtenerDetallesPorVenta(idVenta);
            listaDetalles.setAll(detalles);
        } catch (NumberFormatException e) {
            mostrarAlerta("El ID de venta debe ser un número válido.");
        }
    }

    @FXML
    private void agregarDetalle() {
        try {
            int idVenta = Integer.parseInt(txtIdVenta.getText());
            int idProducto = Integer.parseInt(txtIdProducto.getText());
            int cantidad = Integer.parseInt(txtCantidad.getText());
            BigDecimal precioUnitario = new BigDecimal(txtPrecioUnitario.getText());

            DetalleVenta detalle = new DetalleVenta();
            detalle.setVentaId(idVenta);
            detalle.setProductoId(idProducto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioUnitario);
            detalle.calcularSubtotal();

            if (detalleDAO.insertarDetalleVenta(detalle)) {
                buscarDetallesPorVenta();
                limpiarCampos();
            } else {
                mostrarAlerta("Error al agregar el detalle.");
            }

        } catch (Exception e) {
            mostrarAlerta("Verifica los campos: deben ser números válidos.");
            e.printStackTrace();
        }
    }

    @FXML
    private void eliminarDetalle() {
        DetalleVenta seleccionado = tablaDetalles.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            if (detalleDAO.eliminarDetalleVenta(seleccionado.getIdDetalle())) {
                buscarDetallesPorVenta();
            } else {
                mostrarAlerta("Error al eliminar el detalle.");
            }
        } else {
            mostrarAlerta("Selecciona un detalle primero.");
        }
    }

    private void limpiarCampos() {
        txtIdProducto.clear();
        txtCantidad.clear();
        txtPrecioUnitario.clear();
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

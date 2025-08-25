// ✅ DevolucionesVistaController.java actualizado
package com.minimarket.app.vista;

import com.minimarket.app.controlador.DevolucionesController;
import com.minimarket.app.dao.DevolucionesDAO;
import com.minimarket.app.modelo.Devoluciones;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public class DevolucionesVistaController {

    @FXML private TextField txtId;
    @FXML private TextField txtVentaId;
    @FXML private TextField txtProductoId;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtMotivo;
    @FXML private ComboBox<String> comboEstado;
    @FXML private TextField txtMonto;
    @FXML private TextArea txtComentarios;

    @FXML private TableView<Devoluciones> tablaDevoluciones;
    @FXML private TableColumn<Devoluciones, Integer> colId;
    @FXML private TableColumn<Devoluciones, Integer> colVentaId;
    @FXML private TableColumn<Devoluciones, Integer> colProductoId;
    @FXML private TableColumn<Devoluciones, Integer> colCantidad;
    @FXML private TableColumn<Devoluciones, String> colMotivo;
    @FXML private TableColumn<Devoluciones, String> colEstado;
    @FXML private TableColumn<Devoluciones, BigDecimal> colMonto;
    @FXML private TableColumn<Devoluciones, LocalDateTime> colFecha;

    private ObservableList<Devoluciones> listaDevoluciones;
    private final DevolucionesController controller = new DevolucionesController(new DevolucionesDAO());

    @FXML
    public void initialize() {
        comboEstado.setItems(FXCollections.observableArrayList(controller.obtenerEstadosValidos()));
        listaDevoluciones = FXCollections.observableArrayList(controller.obtenerTodas());

        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getId()).asObject());
        colVentaId.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getVentaId()).asObject());
        colProductoId.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getProductoId()).asObject());
        colCantidad.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getCantidad()).asObject());
        colMotivo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getMotivo()));
        colEstado.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getEstado()));
        colMonto.setCellValueFactory(d -> new javafx.beans.property.SimpleObjectProperty<>(d.getValue().getMontoReembolso()));
        colFecha.setCellValueFactory(d -> new javafx.beans.property.SimpleObjectProperty<>(d.getValue().getFechaDevolucion()));

        tablaDevoluciones.setItems(listaDevoluciones);
    }

    @FXML
    public void onRegistrar() {
        try {
            Devoluciones d = construirDevolucionDesdeFormulario();
            d.setFechaDevolucion(LocalDateTime.now());
            if (controller.registrarDevolucion(d)) {
                listaDevoluciones.setAll(controller.obtenerTodas());
                limpiarCampos();
                mostrarAlerta("✅ Devolución registrada correctamente");
            }
        } catch (Exception e) {
            mostrarAlerta("❌ Error: " + e.getMessage());
        }
    }

    @FXML
    public void onActualizar() {
        try {
            Devoluciones d = construirDevolucionDesdeFormulario();
            d.setId(Integer.parseInt(txtId.getText()));
            d.setFechaDevolucion(LocalDateTime.now());
            if (controller.actualizarDevolucion(d)) {
                listaDevoluciones.setAll(controller.obtenerTodas());
                limpiarCampos();
                mostrarAlerta("✅ Devolución actualizada correctamente");
            }
        } catch (Exception e) {
            mostrarAlerta("❌ Error: " + e.getMessage());
        }
    }

    @FXML
    public void onEliminar() {
        try {
            int id = Integer.parseInt(txtId.getText());
            if (controller.eliminarDevolucion(id)) {
                listaDevoluciones.setAll(controller.obtenerTodas());
                limpiarCampos();
                mostrarAlerta("✅ Devolución eliminada correctamente");
            }
        } catch (Exception e) {
            mostrarAlerta("❌ Error: " + e.getMessage());
        }
    }

    @FXML
    public void onBuscarPorID() {
        try {
            int id = Integer.parseInt(txtId.getText());
            Optional<Devoluciones> d = controller.obtenerDevolucionPorId(id);
            if (d.isPresent()) {
                cargarFormulario(d.get());
            } else {
                mostrarAlerta("⚠️ No se encontró devolución con ese ID");
            }
        } catch (Exception e) {
            mostrarAlerta("❌ Error: " + e.getMessage());
        }
    }

    @FXML
    public void onProcesarDevolucion() {
        try {
            int id = Integer.parseInt(txtId.getText());
            boolean procesado = controller.procesarDevolucion(id);
            if (procesado) {
                listaDevoluciones.setAll(controller.obtenerTodas());
                limpiarCampos();
                mostrarAlerta("✅ Devolución procesada correctamente (stock y cuenta actualizados)");
            } else {
                mostrarAlerta("⚠️ No se pudo procesar la devolución. Revisa si ya fue completada o si el ID es válido.");
            }
        } catch (Exception e) {
            mostrarAlerta("❌ Error al procesar devolución: " + e.getMessage());
        }
    }

    @FXML
    public void onLimpiar() {
        limpiarCampos();
    }

    private void limpiarCampos() {
        txtId.clear(); txtVentaId.clear(); txtProductoId.clear(); txtCantidad.clear(); txtMotivo.clear();
        comboEstado.getSelectionModel().clearSelection(); txtMonto.clear(); txtComentarios.clear();
    }

    private Devoluciones construirDevolucionDesdeFormulario() {
        Devoluciones d = new Devoluciones();
        d.setVentaId(Integer.parseInt(txtVentaId.getText()));
        d.setProductoId(Integer.parseInt(txtProductoId.getText()));
        d.setCantidad(Integer.parseInt(txtCantidad.getText()));
        d.setMotivo(txtMotivo.getText());
        d.setEstado(comboEstado.getValue());
        d.setMontoReembolso(new BigDecimal(txtMonto.getText()));
        d.setComentarios(txtComentarios.getText());
        return d;
    }

    private void cargarFormulario(Devoluciones d) {
        txtId.setText(String.valueOf(d.getId()));
        txtVentaId.setText(String.valueOf(d.getVentaId()));
        txtProductoId.setText(String.valueOf(d.getProductoId()));
        txtCantidad.setText(String.valueOf(d.getCantidad()));
        txtMotivo.setText(d.getMotivo());
        comboEstado.setValue(d.getEstado());
        txtMonto.setText(d.getMontoReembolso().toString());
        txtComentarios.setText(d.getComentarios());
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

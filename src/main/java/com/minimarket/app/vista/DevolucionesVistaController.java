package com.minimarket.app.vista;

import com.minimarket.app.controlador.DevolucionesController;
import com.minimarket.app.dao.DevolucionesDAO;
import com.minimarket.app.modelo.Devoluciones;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class DevolucionesVistaController {

    @FXML private TextField txtId;
    @FXML private TextField txtVentaId;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtMotivo;
    @FXML private ComboBox<String> comboEstado;
    @FXML private TextField txtMonto;
    @FXML private TextArea txtComentarios;

    @FXML private TextField txtBuscarFactura;
    @FXML private TextField txtBuscarCedula;

    @FXML private TableView<Devoluciones> tablaDevoluciones;
    @FXML private TableColumn<Devoluciones, Integer> colVentaId;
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

        colVentaId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getVentaId()).asObject());
        colCantidad.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getCantidad()).asObject());
        colMotivo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMotivo()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colMonto.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getMontoReembolso()));
        colFecha.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getFechaDevolucion()));

        tablaDevoluciones.setItems(listaDevoluciones);

        // Selección de fila completa
        tablaDevoluciones.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) cargarFormulario(newSel);
        });
    }

    @FXML public void onRegistrar() { procesarFormulario(() -> controller.registrarDevolucion(construirDevolucionDesdeFormulario()), "registrada"); }
    @FXML public void onActualizar() { procesarFormulario(() -> controller.actualizarDevolucion(construirDevolucionDesdeFormulario()), "actualizada"); }
    @FXML public void onEliminar() {
        try {
            int id = Integer.parseInt(txtId.getText());
            if (controller.eliminarDevolucion(id)) { actualizarTabla(); limpiarCampos(); mostrarAlerta("✅ Devolución eliminada correctamente"); }
        } catch (Exception e) { mostrarAlerta("❌ Error: " + e.getMessage()); }
    }

    @FXML public void onBuscarPorFactura() {
        try {
            int ventaId = Integer.parseInt(txtBuscarFactura.getText());
            List<Devoluciones> resultados = controller.obtenerDevolucionesPorFactura(ventaId);
            listaDevoluciones.setAll(resultados);
            if (resultados.isEmpty()) mostrarAlerta("⚠️ No se encontraron devoluciones para la factura #" + ventaId);
        } catch (Exception e) { mostrarAlerta("❌ Error: " + e.getMessage()); }
    }

    @FXML public void onBuscarPorCedula() {
        try {
            String cedula = txtBuscarCedula.getText();
            List<Devoluciones> resultados = controller.obtenerDevolucionesPorCedula(cedula);
            listaDevoluciones.setAll(resultados);
            if (resultados.isEmpty()) mostrarAlerta("⚠️ No se encontraron devoluciones para la cédula: " + cedula);
        } catch (Exception e) { mostrarAlerta("❌ Error: " + e.getMessage()); }
    }

    @FXML public void onProcesarDevolucion() {
        try {
            int id = Integer.parseInt(txtId.getText());
            if (controller.procesarDevolucion(id)) { actualizarTabla(); limpiarCampos(); mostrarAlerta("✅ Devolución procesada correctamente"); }
            else mostrarAlerta("⚠️ No se pudo procesar la devolución. Verifica ID o estado");
        } catch (Exception e) { mostrarAlerta("❌ Error: " + e.getMessage()); }
    }

    @FXML public void onLimpiar() { limpiarCampos(); }

    private void limpiarCampos() {
        txtId.clear(); txtVentaId.clear(); txtCantidad.clear(); txtMotivo.clear(); comboEstado.getSelectionModel().clearSelection();
        txtMonto.clear(); txtComentarios.clear(); txtBuscarFactura.clear(); txtBuscarCedula.clear();
        tablaDevoluciones.getSelectionModel().clearSelection();
    }

    private Devoluciones construirDevolucionDesdeFormulario() {
        Devoluciones d = new Devoluciones();
        if (!txtId.getText().isBlank()) d.setId(Integer.parseInt(txtId.getText()));
        d.setVentaId(Integer.parseInt(txtVentaId.getText()));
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
        txtCantidad.setText(String.valueOf(d.getCantidad()));
        txtMotivo.setText(d.getMotivo());
        comboEstado.setValue(d.getEstado());
        txtMonto.setText(d.getMontoReembolso().toString());
        txtComentarios.setText(d.getComentarios());
    }

    private void actualizarTabla() { listaDevoluciones.setAll(controller.obtenerTodas()); }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION); alert.setHeaderText(null); alert.setContentText(mensaje); alert.showAndWait();
    }

    private void procesarFormulario(FormularioAccion accion, String mensaje) {
        try { if (accion.ejecutar()) { actualizarTabla(); limpiarCampos(); mostrarAlerta("✅ Devolución " + mensaje + " correctamente"); } }
        catch (Exception e) { mostrarAlerta("❌ Error: " + e.getMessage()); }
    }

    @FunctionalInterface
    interface FormularioAccion { boolean ejecutar() throws Exception; }
}

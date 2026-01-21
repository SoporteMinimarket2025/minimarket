package com.minimarket.app.vista;

import com.minimarket.app.controlador.DevolucionesController;
import com.minimarket.app.modelo.Devoluciones;
import com.minimarket.app.util.Sesion;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;

import java.time.LocalDate;

/**
 * Controlador de la vista Devoluciones
 *
 * Responsabilidades:
 * - Manejar eventos de la vista
 * - Llamar SOLO al Controller (no DAO)
 * - Cargar tablas y formularios
 */
public class DevolucionesVistaController {

    // =========================
    // CONTROLLER
    // =========================
    private final DevolucionesController controller = new DevolucionesController();

    // =========================
    // BÚSQUEDA
    // =========================
    @FXML private TextField txtIdentificacion;

    // =========================
    // TABLA PRODUCTOS DE LA VENTA
    // =========================
    @FXML private TableView<Devoluciones> tablaProductosVenta;
    @FXML private TableColumn<Devoluciones, String> colProdVenta;
    @FXML private TableColumn<Devoluciones, Number> colCantVendida;

    // =========================
    // TABLA DEVOLUCIONES
    // =========================
    @FXML private TableView<Devoluciones> tablaDevoluciones;
    @FXML private TableColumn<Devoluciones, Number> colIdDev;
    @FXML private TableColumn<Devoluciones, String> colCliente;
    @FXML private TableColumn<Devoluciones, String> colProducto;
    @FXML private TableColumn<Devoluciones, Number> colCantidad;
    @FXML private TableColumn<Devoluciones, String> colMotivo;
    @FXML private TableColumn<Devoluciones, LocalDate> colFecha;
    @FXML private TableColumn<Devoluciones, String> colUsuario;

    // =========================
    // FORMULARIO
    // =========================
    @FXML private TextField txtCliente;
    @FXML private TextField txtProducto;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cbMotivo;
    @FXML private TextArea txtObservaciones;

    // =========================
    // CAMPOS OCULTOS
    // =========================
    @FXML private TextField txtIdVenta;
    @FXML private TextField txtIdDetalle;
    @FXML private TextField txtIdProducto;
    @FXML private TextField txtIdFactura;
    @FXML private TextField txtIdCliente;

    // =========================
    // INICIALIZACIÓN
    // =========================
    @FXML
    public void initialize() {

        // Motivos válidos (deben coincidir con ENUM en BD)
        cbMotivo.getItems().addAll(
                "defectuoso",
                "vencido",
                "cliente insatisfecho",
                "error en venta",
                "otros"
        );

        // ---- TABLA PRODUCTOS VENDIDOS ----
        colProdVenta.setCellValueFactory(c -> c.getValue().nombreProductoProperty());
        colCantVendida.setCellValueFactory(c -> c.getValue().cantidadProperty());

        tablaProductosVenta.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, o, d) -> cargarProductoSeleccionado(d));

        // ---- TABLA DEVOLUCIONES ----
        colIdDev.setCellValueFactory(c -> c.getValue().idDevolucionProperty());
        colCliente.setCellValueFactory(c -> c.getValue().nombreClienteProperty());
        colProducto.setCellValueFactory(c -> c.getValue().nombreProductoProperty());
        colCantidad.setCellValueFactory(c -> c.getValue().cantidadProperty());
        colMotivo.setCellValueFactory(c -> c.getValue().motivoProperty());
        colFecha.setCellValueFactory(c -> c.getValue().fechaDevolucionProperty());
        colUsuario.setCellValueFactory(c -> c.getValue().nombreUsuarioProperty());

        cargarDevoluciones();
    }

    // =====================================================
    // BUSCAR VENTA POR IDENTIFICACIÓN
    // =====================================================
    @FXML
    private void onBuscarIdentificacion(KeyEvent e) {

        String ident = txtIdentificacion.getText().trim();

        if (ident.length() < 6) {
            tablaProductosVenta.getItems().clear();
            return;
        }

        ObservableList<Devoluciones> lista =
                controller.buscarProductosVentaPorIdentificacion(ident);

        tablaProductosVenta.setItems(lista);
    }

    // =====================================================
    // REGISTRAR DEVOLUCIÓN
    // =====================================================
    @FXML
    private void onRegistrar() {

        if (txtIdDetalle.getText().isBlank() || cbMotivo.getValue() == null) {
            mostrarAlerta("Complete los datos de la devolución");
            return;
        }

        try {
            Devoluciones d = new Devoluciones();

            d.setIdVenta(Integer.parseInt(txtIdVenta.getText()));
            d.setIdDetalle(Integer.parseInt(txtIdDetalle.getText()));
            d.setIdProducto(Integer.parseInt(txtIdProducto.getText()));
            d.setCantidad(Integer.parseInt(txtCantidad.getText()));
            d.setMotivo(cbMotivo.getValue());
            d.setObservaciones(txtObservaciones.getText());
            d.setIdCliente(Integer.parseInt(txtIdCliente.getText()));
            d.setIdUsuario(Sesion.getUsuarioActual().getId());

            String r = controller.registrarDevolucion(d);

            if (r == null) {
                mostrarInfo("Éxito", "Devolución registrada");
                cargarDevoluciones();
                onLimpiar();
            } else {
                mostrarAlerta(r);
            }

        } catch (Exception ex) {
            mostrarAlerta("Datos inválidos");
        }
    }

    // =====================================================
    // ELIMINAR DEVOLUCIÓN
    // =====================================================
    @FXML
    private void onEliminar() {

        Devoluciones d = tablaDevoluciones.getSelectionModel().getSelectedItem();
        if (d == null) {
            mostrarAlerta("Seleccione una devolución");
            return;
        }

        controller.eliminarDevolucion(d.getIdDevolucion());
        cargarDevoluciones();
    }

    // =====================================================
    // LIMPIAR FORMULARIO
    // =====================================================
    @FXML
    private void onLimpiar() {

        txtIdentificacion.clear();
        txtCliente.clear();
        txtProducto.clear();
        txtCantidad.clear();
        txtObservaciones.clear();
        cbMotivo.getSelectionModel().clearSelection();

        txtIdVenta.clear();
        txtIdDetalle.clear();
        txtIdProducto.clear();
        txtIdFactura.clear();
        txtIdCliente.clear();

        tablaProductosVenta.getItems().clear();
    }

    // =====================================================
    // AUXILIARES
    // =====================================================
    private void cargarProductoSeleccionado(Devoluciones d) {

        if (d == null) return;

        txtProducto.setText(d.getNombreProducto());
        txtCliente.setText(d.getNombreCliente());

        txtIdVenta.setText(String.valueOf(d.getIdVenta()));
        txtIdDetalle.setText(String.valueOf(d.getIdDetalle()));
        txtIdProducto.setText(String.valueOf(d.getIdProducto()));
        txtIdCliente.setText(String.valueOf(d.getIdCliente()));
    }

    private void cargarDevoluciones() {
        tablaDevoluciones.setItems(controller.obtenerDevoluciones());
    }

    private void mostrarAlerta(String m) {
        new Alert(Alert.AlertType.WARNING, m).showAndWait();
    }

    private void mostrarInfo(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, m);
        a.setHeaderText(t);
        a.showAndWait();
    }
}

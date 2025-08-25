package com.minimarket.app.vista;

import com.minimarket.app.controlador.InventarioController;
import com.minimarket.app.modelo.Inventario;
import com.minimarket.app.util.Sesion;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InventarioVistaController {

    @FXML private TextField txtNombre, txtDescripcion, txtCantidad, txtPrecio, txtProveedor, txtBuscarNombre;
    @FXML private DatePicker dateVencimiento;
    @FXML private Label lblAdvertenciaVencimiento;
    @FXML private Button btnAgregar, btnActualizar, btnEliminar, btnLimpiar;
    @FXML private CheckBox checkVencidos;

    @FXML private TableView<Inventario> tablaInventario;
    @FXML private TableColumn<Inventario, Integer> colId;
    @FXML private TableColumn<Inventario, String> colNombre;
    @FXML private TableColumn<Inventario, String> colDescripcion;
    @FXML private TableColumn<Inventario, Integer> colCantidad;
    @FXML private TableColumn<Inventario, BigDecimal> colPrecio;
    @FXML private TableColumn<Inventario, String> colProveedor;
    @FXML private TableColumn<Inventario, String> colIngreso;
    @FXML private TableColumn<Inventario, String> colVencimiento;

    private final InventarioController controller = new InventarioController();
    private ObservableList<Inventario> lista;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getIdProducto()).asObject());
        colNombre.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getNombre()));
        colDescripcion.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDescripcion()));
        colCantidad.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getCantidad()).asObject());
        colPrecio.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getPrecio()));
        colProveedor.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getProveedor()));
        colIngreso.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getFechaIngreso().toLocalDate().toString()));
        colVencimiento.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getFechaVencimiento() != null ? data.getValue().getFechaVencimiento().toString() : ""));

        tablaInventario.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, nuevo) -> {
            if (nuevo != null) {
                txtNombre.setText(nuevo.getNombre());
                txtDescripcion.setText(nuevo.getDescripcion());
                txtCantidad.setText(String.valueOf(nuevo.getCantidad()));
                txtPrecio.setText(String.valueOf(nuevo.getPrecio()));
                txtProveedor.setText(nuevo.getProveedor());
                dateVencimiento.setValue(nuevo.getFechaVencimiento());

                lblAdvertenciaVencimiento.setVisible(nuevo.estaVencido() || nuevo.estaPorVencer(3));
            }
        });

        cargarTabla();
        aplicarPermisosPorRol();
    }

    private void cargarTabla() {
        lista = FXCollections.observableArrayList(controller.obtenerTodosLosProductos());
        tablaInventario.setItems(lista);
    }

    private void aplicarPermisosPorRol() {
        boolean esAdmin = Sesion.esAdmin();
        btnAgregar.setVisible(esAdmin);
        btnActualizar.setVisible(esAdmin);
        btnEliminar.setVisible(esAdmin);
    }

    @FXML
    private void onAgregar() {
        if (!Sesion.esAdmin()) return;

        try {
            String nombre = txtNombre.getText();
            String descripcion = txtDescripcion.getText();
            int cantidad = Integer.parseInt(txtCantidad.getText());
            BigDecimal precio = new BigDecimal(txtPrecio.getText());
            String proveedor = txtProveedor.getText();
            LocalDate fechaVenc = dateVencimiento.getValue();

            if (controller.agregarProducto(nombre, descripcion, cantidad, precio, proveedor, fechaVenc)) {
                cargarTabla();
                limpiarCampos();
                mostrarAlerta("✅ Éxito", "Producto agregado.");

                if (fechaVenc != null) {
                    if (fechaVenc.isBefore(LocalDate.now())) {
                        mostrarAlerta("⚠ Producto vencido", "El producto ya está vencido.");
                    } else if (fechaVenc.isBefore(LocalDate.now().plusDays(7))) {
                        mostrarAlerta("⚠ Advertencia", "El producto está próximo a vencer (menos de 7 días).");
                    }
                }
            } else {
                mostrarAlerta("❌ Error", "No se pudo agregar el producto.");
            }
        } catch (Exception e) {
            mostrarAlerta("❌ Error", "Datos inválidos: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        if (!Sesion.esAdmin()) return;

        Inventario seleccionado = tablaInventario.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            try {
                int id = seleccionado.getIdProducto();
                String nombre = txtNombre.getText();
                String descripcion = txtDescripcion.getText();
                int cantidad = Integer.parseInt(txtCantidad.getText());
                BigDecimal precio = new BigDecimal(txtPrecio.getText());
                String proveedor = txtProveedor.getText();
                LocalDate fechaVenc = dateVencimiento.getValue();

                if (controller.actualizarProducto(id, nombre, descripcion, cantidad, precio, proveedor, fechaVenc)) {
                    cargarTabla();
                    limpiarCampos();
                    mostrarAlerta("✅ Éxito", "Producto actualizado.");
                } else {
                    mostrarAlerta("❌ Error", "No se pudo actualizar.");
                }
            } catch (Exception e) {
                mostrarAlerta("❌ Error", "Datos inválidos: " + e.getMessage());
            }
        } else {
            mostrarAlerta("⚠ Aviso", "Selecciona un producto.");
        }
    }

    @FXML
    private void onEliminar() {
        if (!Sesion.esAdmin()) return;

        Inventario seleccionado = tablaInventario.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            if (controller.eliminarProducto(seleccionado.getIdProducto())) {
                lista.remove(seleccionado);
                limpiarCampos();
                mostrarAlerta("✅ Éxito", "Producto eliminado.");
            } else {
                mostrarAlerta("❌ Error", "No se pudo eliminar.");
            }
        } else {
            mostrarAlerta("⚠ Aviso", "Selecciona un producto.");
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarCampos();
    }

    @FXML
    private void onFiltrar() {
        String nombreBuscado = txtBuscarNombre.getText().trim().toLowerCase();
        boolean soloVencidos = checkVencidos.isSelected();

        lista = FXCollections.observableArrayList(controller.obtenerTodosLosProductos());

        ObservableList<Inventario> filtrados = lista.filtered(item -> {
            boolean coincideNombre = item.getNombre().toLowerCase().contains(nombreBuscado);
            boolean estaVencido = item.estaVencido();
            return coincideNombre && (!soloVencidos || estaVencido);
        });

        tablaInventario.setItems(filtrados);
    }

    private void limpiarCampos() {
        txtNombre.clear();
        txtDescripcion.clear();
        txtCantidad.clear();
        txtPrecio.clear();
        txtProveedor.clear();
        txtBuscarNombre.clear();
        dateVencimiento.setValue(null);
        tablaInventario.getSelectionModel().clearSelection();
        lblAdvertenciaVencimiento.setVisible(false);
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

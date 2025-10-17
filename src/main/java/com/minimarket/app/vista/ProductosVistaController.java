package com.minimarket.app.vista;

import com.minimarket.app.controlador.CategoriaController;
import com.minimarket.app.controlador.ProductoController;
import com.minimarket.app.modelo.Categoria;
import com.minimarket.app.modelo.Producto;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ProductosVistaController {

    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colCategoria;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, String> colFechaVencimiento;
    @FXML private TableColumn<Producto, String> colFechaEntrada;

    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;
    @FXML private ComboBox<Categoria> comboCategoria;
    @FXML private DatePicker dateVencimiento;
    @FXML private DatePicker dateEntrada;
    @FXML private TextField txtBuscarNombre;

    private final ProductoController productoController = new ProductoController();
    private final CategoriaController categoriaController = new CategoriaController();
    private final ObservableList<Producto> listaProductos = FXCollections.observableArrayList();
    private Producto productoSeleccionado;

    @FXML
    public void initialize() {
        configurarColumnas();
        cargarProductos();
        cargarCategorias();

        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                productoSeleccionado = newVal;
                cargarFormulario(newVal);
            }
        });
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));
        colNombre.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getNombre()));
        colCategoria.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getCategoria() != null ? data.getValue().getCategoria().getNombre() : "Sin categoría"
        ));
        colStock.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getStock()));
        colFechaVencimiento.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getFechaVencimiento() != null ? data.getValue().getFechaVencimiento().toString() : "No aplica"
        ));
        colFechaEntrada.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getFechaEntrada() != null ? data.getValue().getFechaEntrada().toString() : "No registrada"
        ));
    }

    @FXML
    public void cargarProductos() {
        listaProductos.setAll(productoController.obtenerTodos());
        tablaProductos.setItems(listaProductos);
    }

    private void cargarCategorias() {
        CategoriaController categoriaController = new CategoriaController();
        List<Categoria> categoriasBD = categoriaController.obtenerTodasLasCategorias();
        ObservableList<Categoria> categorias = FXCollections.observableArrayList(categoriasBD);
        comboCategoria.setItems(categorias);
    }

    @FXML
    private void agregarProducto() {
        try {
            String nombre = txtNombre.getText();
            BigDecimal precio = new BigDecimal(txtPrecio.getText()); // ✅ BigDecimal
            int stock = Integer.parseInt(txtStock.getText());
            Categoria categoria = comboCategoria.getValue();
            LocalDate vencimiento = dateVencimiento.getValue();
            LocalDate entrada = dateEntrada.getValue() != null ? dateEntrada.getValue() : LocalDate.now();

            if (nombre.isEmpty() || categoria == null) {
                mostrarAlerta("Campos incompletos", "Por favor completa todos los campos obligatorios.");
                return;
            }

            Producto nuevo = new Producto(0, nombre, precio, stock, categoria, vencimiento, entrada);
            if (productoController.agregar(nuevo)) {
                mostrarAlerta("✅ Producto agregado", "El producto fue agregado correctamente.");
                cargarProductos();
                limpiarFormulario();
            } else {
                mostrarAlerta("❌ Error", "No se pudo agregar el producto.");
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("⚠️ Error de formato", "Verifica que el precio y el stock sean números válidos.");
        }
    }

    @FXML
    private void editarProducto() {
        if (productoSeleccionado == null) {
            mostrarAlerta("⚠️ Selección requerida", "Selecciona un producto de la tabla para editar.");
            return;
        }

        try {
            productoSeleccionado.setNombre(txtNombre.getText());
            productoSeleccionado.setPrecio(new BigDecimal(txtPrecio.getText())); // ✅ BigDecimal
            productoSeleccionado.setStock(Integer.parseInt(txtStock.getText()));
            productoSeleccionado.setCategoria(comboCategoria.getValue());
            productoSeleccionado.setFechaVencimiento(dateVencimiento.getValue());
            productoSeleccionado.setFechaEntrada(dateEntrada.getValue());

            if (productoController.actualizar(productoSeleccionado)) {
                mostrarAlerta("✅ Producto actualizado", "Los cambios fueron guardados.");
                cargarProductos();
                limpiarFormulario();
            } else {
                mostrarAlerta("❌ Error", "No se pudo actualizar el producto.");
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("⚠️ Error de formato", "Verifica que el precio y stock sean correctos.");
        }
    }

    @FXML
    private void eliminarProducto() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            boolean eliminado = productoController.eliminar(seleccionado.getId());
            if (eliminado) {
                mostrarAlerta("✅ Eliminado", "Producto eliminado correctamente.");
                cargarProductos();
                limpiarFormulario();
            } else {
                mostrarAlerta("❌ Error", "No se pudo eliminar el producto.");
            }
        } else {
            mostrarAlerta("⚠️ Selección requerida", "Debes seleccionar un producto para eliminar.");
        }
    }

    @FXML
    private void buscarPorNombre() {
        String nombre = txtBuscarNombre.getText();
        if (nombre.isEmpty()) {
            cargarProductos();
        } else {
            listaProductos.setAll(productoController.buscarPorNombre(nombre));
            tablaProductos.setItems(listaProductos);
        }
    }

    @FXML
    private void filtrarPorVencimiento() {
        listaProductos.setAll(productoController.obtenerProductosPorVencer(30));
        tablaProductos.setItems(listaProductos);
    }

    @FXML
    public void limpiarFormulario() {
        txtNombre.clear();
        txtPrecio.clear();
        txtStock.clear();
        comboCategoria.setValue(null);
        dateVencimiento.setValue(null);
        dateEntrada.setValue(null);
        productoSeleccionado = null;
    }

    private void cargarFormulario(Producto p) {
        txtNombre.setText(p.getNombre());
        txtPrecio.setText(p.getPrecio() != null ? p.getPrecio().toPlainString() : ""); // ✅ BigDecimal
        txtStock.setText(String.valueOf(p.getStock()));
        comboCategoria.setValue(p.getCategoria());
        dateVencimiento.setValue(p.getFechaVencimiento());
        dateEntrada.setValue(p.getFechaEntrada());
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }
}

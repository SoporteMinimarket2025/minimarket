package com.minimarket.app.vista;

import com.minimarket.app.controlador.ProductoController;
import com.minimarket.app.modelo.Producto;
import com.minimarket.app.config.ConexionDB;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador de la vista de gestión de productos.
 */
public class ProductosVistaController {

    // ===== Elementos FXML =====
    @FXML private TextField txtId;
    @FXML private TextField txtCodigo;        // NUEVO campo código
    @FXML private TextField txtNombre;
    @FXML private TextArea txtDescripcion;
    @FXML private TextField txtPrecio;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private ComboBox<String> cbProveedor;
    @FXML private CheckBox chkActivo;
    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, String> colCodigo;    // NUEVA columna código
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colDescripcion;
    @FXML private TableColumn<Producto, Number> colPrecio;
    @FXML private TableColumn<Producto, String> colCategoria;
    @FXML private TableColumn<Producto, String> colProveedor;
    @FXML private TableColumn<Producto, Boolean> colActivo;
    @FXML private TextField txtBuscar;

    // ===== Atributos internos =====
    private final ProductoController productoController = new ProductoController();
    private final Map<String, Integer> categoriaMap = new HashMap<>();
    private final Map<String, Integer> proveedorMap = new HashMap<>();

    // ===== Inicialización =====
    @FXML
    public void initialize() {
        configurarTabla();
        cargarCategorias();
        cargarProveedores();
        listarProductos();

        // Listener para autocompletar al escribir en txtCodigo
        txtCodigo.textProperty().addListener((obs, oldText, newText) -> {
            if (newText != null && !newText.trim().isEmpty()) {
                ObservableList<Producto> resultados = productoController.buscarPorCodigo(newText.trim());
                if (!resultados.isEmpty()) {
                    Producto p = resultados.get(0);  // toma el primer resultado
                    txtId.setText(String.valueOf(p.getId()));
                    txtNombre.setText(p.getNombre());
                    txtDescripcion.setText(p.getDescripcion());
                    txtPrecio.setText(String.valueOf(p.getPrecio()));
                    cbCategoria.setValue(p.getCategoriaNombre());
                    cbProveedor.setValue(p.getProveedorNombre());
                    chkActivo.setSelected(p.isActivo());
                } else {
                    limpiarCamposExceptoCodigo();
                }
            } else {
                limpiarCamposExceptoCodigo();
            }
        });
    }

    /**
     * Configura las columnas de la tabla para que muestren los datos del modelo.
     */
    private void configurarTabla() {
        colCodigo.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getCodigo()));
        colNombre.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getNombre()));
        colDescripcion.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getDescripcion()));
        colPrecio.setCellValueFactory(cell -> new javafx.beans.property.SimpleDoubleProperty(cell.getValue().getPrecio()));
        colCategoria.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getCategoriaNombre()));
        colProveedor.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getProveedorNombre()));
        colActivo.setCellValueFactory(cell -> new javafx.beans.property.SimpleBooleanProperty(cell.getValue().isActivo()));
    }

    private void cargarCategorias() {
        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, nombre FROM categorias")) {

            cbCategoria.getItems().clear();
            while (rs.next()) {
                String nombre = rs.getString("nombre");
                int id = rs.getInt("id");
                cbCategoria.getItems().add(nombre);
                categoriaMap.put(nombre, id);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarProveedores() {
        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, nombre FROM proveedores")) {

            cbProveedor.getItems().clear();
            while (rs.next()) {
                String nombre = rs.getString("nombre");
                int id = rs.getInt("id");
                cbProveedor.getItems().add(nombre);
                proveedorMap.put(nombre, id);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void listarProductos() {
        ObservableList<Producto> productos = productoController.obtenerTodos();
        tablaProductos.setItems(productos);
    }

    /**
     * Valida que el precio sea un número válido.
     * @return el precio o null si no es válido.
     */
    private Double obtenerPrecioValido() {
        try {
            return Double.parseDouble(txtPrecio.getText().trim());
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Precio inválido. Ingrese un número válido.", Alert.AlertType.ERROR);
            return null;
        }
    }

    @FXML
    private void onAgregar() {
        if (txtNombre.getText().isEmpty() || txtPrecio.getText().isEmpty()) {
            mostrarAlerta("Error", "Debe ingresar al menos nombre y precio.", Alert.AlertType.ERROR);
            return;
        }
        Double precio = obtenerPrecioValido();
        if (precio == null) return;

        Producto producto = new Producto();
        producto.setCodigo(txtCodigo.getText().trim());
        producto.setNombre(txtNombre.getText().trim());
        producto.setDescripcion(txtDescripcion.getText().trim());
        producto.setPrecio(precio);
        producto.setCategoriaId(categoriaMap.get(cbCategoria.getValue()));
        producto.setProveedorId(proveedorMap.get(cbProveedor.getValue()));
        producto.setActivo(chkActivo.isSelected());

        if (productoController.agregarProducto(producto)) {
            mostrarAlerta("Éxito", "Producto agregado correctamente.", Alert.AlertType.INFORMATION);
            listarProductos();
            limpiarCampos();
        } else {
            mostrarAlerta("Error", "No se pudo agregar el producto.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onActualizar() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Atención", "Debe seleccionar un producto de la tabla.", Alert.AlertType.WARNING);
            return;
        }
        Double precio = obtenerPrecioValido();
        if (precio == null) return;

        seleccionado.setCodigo(txtCodigo.getText().trim());
        seleccionado.setNombre(txtNombre.getText().trim());
        seleccionado.setDescripcion(txtDescripcion.getText().trim());
        seleccionado.setPrecio(precio);
        seleccionado.setCategoriaId(categoriaMap.get(cbCategoria.getValue()));
        seleccionado.setProveedorId(proveedorMap.get(cbProveedor.getValue()));
        seleccionado.setActivo(chkActivo.isSelected());

        if (productoController.actualizarProducto(seleccionado)) {
            mostrarAlerta("Éxito", "Producto actualizado correctamente.", Alert.AlertType.INFORMATION);
            listarProductos();
            limpiarCampos();
        } else {
            mostrarAlerta("Error", "No se pudo actualizar el producto.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onEliminar() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Atención", "Debe seleccionar un producto de la tabla.", Alert.AlertType.WARNING);
            return;
        }

        if (productoController.eliminarProducto(seleccionado.getId())) {
            mostrarAlerta("Éxito", "Producto eliminado correctamente.", Alert.AlertType.INFORMATION);
            listarProductos();
            limpiarCampos();
        } else {
            mostrarAlerta("Error", "No se pudo eliminar el producto.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onBuscar() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            listarProductos();
        } else {
            ObservableList<Producto> resultados = productoController.buscarPorNombre(texto);
            tablaProductos.setItems(resultados);
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarCampos();
    }

    private void limpiarCampos() {
        txtId.clear();
        txtCodigo.clear();
        txtNombre.clear();
        txtDescripcion.clear();
        txtPrecio.clear();
        cbCategoria.getSelectionModel().clearSelection();
        cbProveedor.getSelectionModel().clearSelection();
        chkActivo.setSelected(true);
    }

    // Limpia todos los campos excepto el código (para autocompletar)
    private void limpiarCamposExceptoCodigo() {
        txtId.clear();
        txtNombre.clear();
        txtDescripcion.clear();
        txtPrecio.clear();
        cbCategoria.getSelectionModel().clearSelection();
        cbProveedor.getSelectionModel().clearSelection();
        chkActivo.setSelected(true);
    }

    @FXML
    private void onSeleccionar(MouseEvent event) {
        Producto p = tablaProductos.getSelectionModel().getSelectedItem();
        if (p != null) {
            txtId.setText(String.valueOf(p.getId()));
            txtCodigo.setText(p.getCodigo());
            txtNombre.setText(p.getNombre());
            txtDescripcion.setText(p.getDescripcion());
            txtPrecio.setText(String.valueOf(p.getPrecio()));
            cbCategoria.setValue(p.getCategoriaNombre());
            cbProveedor.setValue(p.getProveedorNombre());
            chkActivo.setSelected(p.isActivo());
        }
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

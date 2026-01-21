package com.minimarket.app.vista;

import com.minimarket.app.controlador.InventarioController;
import com.minimarket.app.controlador.ProductoController;
import com.minimarket.app.modelo.Inventario;
import com.minimarket.app.modelo.Producto;
import com.minimarket.app.modelo.Rol;
import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.util.Sesion;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

public class InventarioVistaController {

    // Campos del formulario
    @FXML private TextField txtId;
    @FXML private ComboBox<Producto> cbProducto;
    @FXML private TextField txtCodigoProducto;
    @FXML private TextField txtCantidad;
    @FXML private DatePicker dpFechaVencimiento;
    @FXML private DatePicker dpFechaEntrada;

    // Tabla y columnas
    @FXML private TableView<Inventario> tablaInventario;
    @FXML private TableColumn<Inventario, String> colProducto;
    @FXML private TableColumn<Inventario, Integer> colCantidad;
    @FXML private TableColumn<Inventario, LocalDate> colFechaVencimiento;
    @FXML private TableColumn<Inventario, LocalDate> colFechaEntrada;

    // Campo búsqueda
    @FXML private TextField txtBuscar;

    // Botones de acción
    @FXML private Button btnAgregar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;

    // Contenedor que envuelve todo el formulario para ocultarlo fácilmente
    @FXML private VBox contenedorFormulario;

    // Controladores de lógica de negocio
    private final InventarioController inventarioController = new InventarioController();
    private final ProductoController productoController = new ProductoController();

    /**
     * Método que se ejecuta al inicializar la vista.
     * Configura la tabla, carga productos, lista inventario,
     * aplica permisos según rol y configura eventos.
     */
    @FXML
    public void initialize() {
        configurarTabla();
        cargarProductos();
        listarInventario();

        // Obtener el usuario actual para controlar visibilidad/edición
        Usuario usuarioActual = Sesion.getUsuarioActual();
        boolean esEmpleado = usuarioActual != null && usuarioActual.getRol() == Rol.EMPLEADO;

        // Aplicar configuración de vista según rol (empleado/admin)
        configurarVistaPorRol(esEmpleado);

        // Listener para actualizar el código cuando se cambia el producto seleccionado
        cbProducto.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtCodigoProducto.setText(newVal.getCodigo());
            } else {
                txtCodigoProducto.clear();
            }
        });

        // Evento para cargar datos al seleccionar un registro en la tabla
        tablaInventario.setOnMouseClicked(this::onSeleccionar);
    }

    /**
     * Configura las columnas de la tabla con las propiedades del modelo Inventario.
     */
    private void configurarTabla() {
        colProducto.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getNombreProducto()));
        colCantidad.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getCantidad()).asObject());
        colFechaVencimiento.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getFechaVencimiento()));
        colFechaEntrada.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getFechaEntrada()));
    }

    /**
     * Carga todos los productos en el ComboBox para selección.
     * Además configura el renderizado para mostrar solo el nombre.
     */
    private void cargarProductos() {
        cbProducto.getItems().clear();
        productoController.obtenerTodos().forEach(producto -> cbProducto.getItems().add(producto));

        cbProducto.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Producto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNombre());
            }
        });

        cbProducto.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Producto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNombre());
            }
        });
    }

    /**
     * Obtiene y muestra la lista completa del inventario en la tabla.
     */
    private void listarInventario() {
        ObservableList<Inventario> lista = inventarioController.listarInventario();
        tablaInventario.setItems(lista);
    }

    /**
     * Agrega un nuevo registro en el inventario desde los campos del formulario.
     */
    @FXML
    private void onAgregar() {
        if (cbProducto.getValue() == null || txtCantidad.getText().isEmpty()) {
            mostrarAlerta("Error", "Debe seleccionar un producto y definir cantidad.", Alert.AlertType.ERROR);
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Cantidad inválida.", Alert.AlertType.ERROR);
            return;
        }

        Inventario inv = new Inventario();
        Producto producto = cbProducto.getValue();
        inv.setProductoId(producto.getId());
        inv.setNombreProducto(producto.getNombre());
        inv.setCodigoProducto(producto.getCodigo());
        inv.setCantidad(cantidad);
        inv.setFechaVencimiento(dpFechaVencimiento.getValue());
        inv.setFechaEntrada(dpFechaEntrada.getValue() != null ? dpFechaEntrada.getValue() : LocalDate.now());

        if (inventarioController.agregarInventario(inv)) {
            mostrarAlerta("Éxito", "Inventario agregado correctamente.", Alert.AlertType.INFORMATION);
            listarInventario();
            limpiarCampos();
        } else {
            mostrarAlerta("Error", "No se pudo agregar inventario.", Alert.AlertType.ERROR);
        }
    }

    /**
     * Actualiza el registro seleccionado con los datos del formulario.
     */
    @FXML
    private void onActualizar() {
        Inventario seleccionado = tablaInventario.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Atención", "Debe seleccionar un registro del inventario.", Alert.AlertType.WARNING);
            return;
        }

        if (cbProducto.getValue() == null) {
            mostrarAlerta("Error", "Debe seleccionar un producto.", Alert.AlertType.ERROR);
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Cantidad inválida.", Alert.AlertType.ERROR);
            return;
        }

        Producto producto = cbProducto.getValue();

        seleccionado.setProductoId(producto.getId());
        seleccionado.setNombreProducto(producto.getNombre());
        seleccionado.setCodigoProducto(producto.getCodigo());
        seleccionado.setCantidad(cantidad);
        seleccionado.setFechaVencimiento(dpFechaVencimiento.getValue());
        seleccionado.setFechaEntrada(dpFechaEntrada.getValue());

        if (inventarioController.actualizarInventario(seleccionado)) {
            mostrarAlerta("Éxito", "Inventario actualizado correctamente.", Alert.AlertType.INFORMATION);
            listarInventario();
            limpiarCampos();
        } else {
            mostrarAlerta("Error", "No se pudo actualizar inventario.", Alert.AlertType.ERROR);
        }
    }

    /**
     * Elimina el registro seleccionado de inventario.
     */
    @FXML
    private void onEliminar() {
        Inventario seleccionado = tablaInventario.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Atención", "Debe seleccionar un registro del inventario.", Alert.AlertType.WARNING);
            return;
        }

        if (inventarioController.eliminarInventario(seleccionado.getId())) {
            mostrarAlerta("Éxito", "Inventario eliminado correctamente.", Alert.AlertType.INFORMATION);
            listarInventario();
            limpiarCampos();
        } else {
            mostrarAlerta("Error", "No se pudo eliminar inventario.", Alert.AlertType.ERROR);
        }
    }

    /**
     * Busca registros de inventario por nombre según texto en el campo búsqueda.
     */
    @FXML
    private void onBuscar() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            listarInventario();
        } else {
            ObservableList<Inventario> resultados = inventarioController.buscarPorNombre(texto);
            tablaInventario.setItems(resultados);
        }
    }

    /**
     * Limpia todos los campos del formulario.
     */
    @FXML
    private void onLimpiar() {
        limpiarCampos();
    }

    /**
     * Carga los datos del registro seleccionado en la tabla hacia el formulario.
     */
    @FXML
    private void onSeleccionar(MouseEvent event) {
        Inventario inv = tablaInventario.getSelectionModel().getSelectedItem();
        if (inv != null) {
            txtId.setText(String.valueOf(inv.getId()));

            // Seleccionar el producto correspondiente en el ComboBox
            productoController.obtenerTodos().stream()
                    .filter(p -> p.getId() == inv.getProductoId())
                    .findFirst()
                    .ifPresent(cbProducto::setValue);

            txtCantidad.setText(String.valueOf(inv.getCantidad()));
            dpFechaVencimiento.setValue(inv.getFechaVencimiento());
            dpFechaEntrada.setValue(inv.getFechaEntrada());

            txtCodigoProducto.setText(inv.getCodigoProducto());
        }
    }

    /**
     * Limpia todos los campos del formulario para una nueva entrada.
     */
    private void limpiarCampos() {
        txtId.clear();
        cbProducto.getSelectionModel().clearSelection();
        txtCodigoProducto.clear();
        txtCantidad.clear();
        dpFechaVencimiento.setValue(null);
        dpFechaEntrada.setValue(null);
    }

    /**
     * Muestra una alerta emergente con el título, mensaje y tipo especificados.
     */
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    /**
     * Configura la vista para que el formulario de registro
     * esté oculto y bloqueado si el usuario es empleado.
     * @param esEmpleado true para ocultar formulario (vista solo lectura)
     */
    public void configurarVistaPorRol(boolean esEmpleado) {
        // Oculta o muestra el contenedor completo del formulario
        contenedorFormulario.setVisible(!esEmpleado);
        contenedorFormulario.setManaged(!esEmpleado);

        // El campo búsqueda siempre visible y habilitado para todos
        txtBuscar.setDisable(false);

        // Si es empleado, deshabilita los botones de formulario para mayor seguridad
        btnAgregar.setDisable(esEmpleado);
        btnActualizar.setDisable(esEmpleado);
        btnEliminar.setDisable(esEmpleado);
        btnLimpiar.setDisable(esEmpleado);
    }
}

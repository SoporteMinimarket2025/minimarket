package com.minimarket.app.vista;

import com.minimarket.app.controlador.ClienteController;
import com.minimarket.app.controlador.UsuarioController;
import com.minimarket.app.controlador.VentaController;
import com.minimarket.app.dao.ClienteDAO;
import com.minimarket.app.modelo.*;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;

public class VentaVistaController {

    @FXML private TextField txtCedulaCliente;
    @FXML private TextField txtCedulaUsuario;
    @FXML private Label lblNombreCliente;
    @FXML private Label lblNombreUsuario;
    @FXML private ComboBox<FormaPago> comboFormaPago;
    @FXML private ComboBox<Producto> comboProducto;
    @FXML private TextField txtCantidad;
    @FXML private TableView<DetalleVenta> tablaDetalles;
    @FXML private TableColumn<DetalleVenta, String> colProducto;
    @FXML private TableColumn<DetalleVenta, Integer> colCantidad;
    @FXML private TableColumn<DetalleVenta, BigDecimal> colPrecio;
    @FXML private TableColumn<DetalleVenta, BigDecimal> colSubtotal;
    @FXML private TableColumn<DetalleVenta, DetalleVenta> colAccion;
    @FXML private Label lblTotal;

    private final VentaController ventaController = new VentaController();
    private final ClienteController clienteController = new ClienteController();
    private final UsuarioController usuarioController = new UsuarioController();

    private final ObservableList<DetalleVenta> detallesVenta = FXCollections.observableArrayList();

    private Cliente clienteSeleccionado;
    private Usuario usuarioSeleccionado;

    @FXML
    public void initialize() {
        // Cargar productos y formas de pago
        comboProducto.setItems(FXCollections.observableArrayList(ventaController.obtenerProductosDisponibles()));
        comboFormaPago.setItems(FXCollections.observableArrayList(FormaPago.values()));

        // Configurar columnas
        colProducto.setCellValueFactory(cellData -> javafx.beans.binding.Bindings.createStringBinding(
                () -> cellData.getValue().getNombreProducto()));
        colCantidad.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getCantidad()).asObject());
        colPrecio.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getPrecioUnitario()));
        colSubtotal.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getSubtotal()));

        // Columna acción (Eliminar)
        colAccion.setCellValueFactory(param -> new ReadOnlyObjectWrapper<>(param.getValue()));
        colAccion.setCellFactory(param -> new TableCell<>() {
            private final Button btnEliminar = new Button("Eliminar");
            {
                btnEliminar.setOnAction(event -> {
                    DetalleVenta detalle = getTableView().getItems().get(getIndex());
                    detallesVenta.remove(detalle);
                    actualizarTotal();
                });
            }
            @Override
            protected void updateItem(DetalleVenta detalle, boolean empty) {
                super.updateItem(detalle, empty);
                setGraphic(empty ? null : btnEliminar);
            }
        });

        tablaDetalles.setItems(detallesVenta);
        actualizarTotal();
    }

    @FXML
    public void buscarClientePorCedula() {
        String cedula = txtCedulaCliente.getText().trim();
        if (cedula.isEmpty()) return;

        clienteSeleccionado = clienteController.buscarPorIdentificacion(cedula);
        if (clienteSeleccionado != null) {
            lblNombreCliente.setText("Cliente: " + clienteSeleccionado.getNombre() + " " + clienteSeleccionado.getApellido());
        } else {
            try {
                clienteSeleccionado = new ClienteDAO().obtenerClienteGenerico();
                lblNombreCliente.setText("Cliente: " + clienteSeleccionado.getNombre() + " (CF)");
                mostrarAlerta("⚠️ Cliente no encontrado", "Se asignará 'Consumidor Final' para la venta.");
            } catch (Exception e) {
                mostrarAlerta("❌ Error crítico", "No se encontró el cliente genérico.");
                clienteSeleccionado = null;
            }
        }
    }

    @FXML
    public void buscarUsuarioPorCedula() {
        String cedula = txtCedulaUsuario.getText().trim();
        if (cedula.isEmpty()) return;

        usuarioSeleccionado = usuarioController.buscarPorIdentificacion(cedula);
        if (usuarioSeleccionado != null) {
            lblNombreUsuario.setText("Usuario: " + usuarioSeleccionado.getNombre() + " " + usuarioSeleccionado.getApellido());
        } else {
            lblNombreUsuario.setText("Usuario: no encontrado");
            mostrarAlerta("❌ Usuario no encontrado", "Debes ingresar una cédula válida de un usuario registrado.");
        }
    }

    @FXML
    public void onAgregarDetalle() {
        Producto producto = comboProducto.getValue();
        if (producto == null || txtCantidad.getText().isEmpty()) {
            mostrarAlerta("Datos incompletos", "Debe seleccionar un producto y especificar la cantidad.");
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText());
            if (cantidad <= 0) {
                mostrarAlerta("Cantidad inválida", "La cantidad debe ser mayor a cero.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Cantidad inválida", "Debe ingresar un número entero para la cantidad.");
            return;
        }

        // Revisar si ya existe el producto en la tabla
        DetalleVenta existente = detallesVenta.stream()
                .filter(d -> d.getIdProducto() == producto.getIdProducto())
                .findFirst().orElse(null);

        if (existente != null) {
            int nuevaCantidad = existente.getCantidad() + cantidad;
            if (!ventaController.hayStockDisponible(producto.getIdProducto(), nuevaCantidad)) {
                mostrarAlerta("Stock insuficiente", "No hay suficiente stock para actualizar la cantidad del producto.");
                return;
            }
            existente.setCantidad(nuevaCantidad);
            existente.calcularSubtotal();
            tablaDetalles.refresh();
        } else {
            if (!ventaController.hayStockDisponible(producto.getIdProducto(), cantidad)) {
                mostrarAlerta("Stock insuficiente", "No hay suficiente stock para el producto seleccionado.");
                return;
            }

            DetalleVenta detalle = new DetalleVenta();
            detalle.setIdProducto(producto.getIdProducto());
            detalle.setNombreProducto(producto.getNombre());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.calcularSubtotal();
            detallesVenta.add(detalle);
        }

        txtCantidad.clear();
        comboProducto.getSelectionModel().clearSelection();
        comboProducto.requestFocus();
        actualizarTotal();
    }

    @FXML
    public void onRegistrarVenta() {
        if (usuarioSeleccionado == null || comboFormaPago.getValue() == null) {
            mostrarAlerta("Campos requeridos", "Debe buscar un usuario y seleccionar una forma de pago.");
            return;
        }

        if (detallesVenta.isEmpty()) {
            mostrarAlerta("Sin productos", "Debe agregar al menos un producto a la venta.");
            return;
        }

        Venta venta = new Venta();
        venta.setClienteId(clienteSeleccionado != null ? clienteSeleccionado.getId() : null);
        venta.setUsuarioId(usuarioSeleccionado.getId());
        venta.setFormaPago(comboFormaPago.getValue());
        venta.setDetalles(FXCollections.observableArrayList(detallesVenta));

        boolean exito = ventaController.registrarVenta(venta);
        if (exito) {
            mostrarAlerta("✅ Venta Exitosa", "La venta fue registrada correctamente.");
            limpiarFormulario();
        } else {
            mostrarAlerta("❌ Error", "Ocurrió un error al registrar la venta. Verifique el stock y los datos ingresados.");
        }
    }

    @FXML
    public void onLimpiarFormulario() {
        limpiarFormulario();
    }

    private void limpiarFormulario() {
        txtCedulaCliente.clear();
        txtCedulaUsuario.clear();
        lblNombreCliente.setText("Cliente: ---");
        lblNombreUsuario.setText("Usuario: ---");
        clienteSeleccionado = null;
        usuarioSeleccionado = null;
        txtCantidad.clear();
        comboProducto.getSelectionModel().clearSelection();
        comboFormaPago.getSelectionModel().clearSelection();
        detallesVenta.clear();
        actualizarTotal();
    }

    private void actualizarTotal() {
        BigDecimal total = detallesVenta.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        lblTotal.setText(total.toPlainString());
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

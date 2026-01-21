package com.minimarket.app.vista;

import com.minimarket.app.controlador.ClienteController;
import com.minimarket.app.controlador.UsuarioController;
import com.minimarket.app.controlador.VentaController;
import com.minimarket.app.modelo.*;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

/**
 * VentaVistaController — controlador de la vista de ventas (FXML).
 *
 * - El controlador assemble los datos de la UI y delega la lógica al VentaController.
 * - Maneja: selección cliente/usuario, agregar detalles, validaciones, pago (efectivo/crédito/Nequi),
 *   registro de venta, generación/envío de factura y refresco de productos.
 *
 * Requisitos previos en tus modelos/DAOs:
 * - Producto.getPrecio() devuelve double (convertimos a BigDecimal aquí).
 * - VentaController.registrarVenta(Venta) realiza la transacción completa (venta, detalles, stock,
 *   cuenta, movimiento, ruta_ticket) usando una única Connection.
 */
public class VentaVistaController {

    // ---------- FXML (enlazados con tu archivo .fxml) ----------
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

    @FXML private TextField txtEfectivoRecibido;
    @FXML private Label lblCambio;
    @FXML private Button btnCalcularCambio;

    // Botones (opcionales, si los enlazas en el FXML)
    @FXML private Button btnRegistrarVenta;
    @FXML private Button btnLimpiar;

    // ---------- Servicios / Controladores (negocio) ----------
    private final VentaController ventaController = new VentaController();
    private final ClienteController clienteController = new ClienteController();
    private final UsuarioController usuarioController = new UsuarioController();

    // ---------- Estado de la vista ----------
    private final ObservableList<DetalleVenta> detallesVenta = FXCollections.observableArrayList();
    private Cliente clienteSeleccionado;
    private Usuario usuarioSeleccionado;

    // Formateador de moneda (Colombia)
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    @FXML
    public void initialize() {
        // Carga inicial de productos y formas de pago
        cargarProductosYFormasPago();

        // Configura columnas y comportamiento de la tabla
        configurarTablaDetalles();

        // Configura eventos de teclado y componentes
        configurarEventos();

        // Recalcular total cuando cambie la lista de detalles
        detallesVenta.addListener((ListChangeListener<DetalleVenta>) c -> actualizarTotal());

        // Mostrar/ocultar campos de efectivo según forma de pago
        comboFormaPago.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean esEfectivo = newVal == FormaPago.EFECTIVO;
            txtEfectivoRecibido.setDisable(!esEfectivo);
            txtEfectivoRecibido.setVisible(esEfectivo);
            lblCambio.setVisible(esEfectivo);
            btnCalcularCambio.setDisable(!esEfectivo);
            btnCalcularCambio.setVisible(esEfectivo);
            if (!esEfectivo) {
                txtEfectivoRecibido.clear();
                lblCambio.setText("");
            }
            actualizarTotal();
        });

        // Estado inicial
        limpiarFormulario();
    }

    // ------------------------
    // Carga y configuración
    // ------------------------
    private void cargarProductosYFormasPago() {
        // Obtener productos con stock > 0 desde VentaController
        comboProducto.setItems(FXCollections.observableArrayList(ventaController.obtenerProductosDisponibles()));

        // Mostrar solo el nombre en el ComboBox
        comboProducto.setConverter(new StringConverter<>() {
            @Override
            public String toString(Producto producto) {
                return (producto == null) ? "" : producto.getNombre();
            }
            @Override
            public Producto fromString(String string) { return null; }
        });

        // Cargar formas de pago (EFECTIVO, CREDITO, NEQUI)
        comboFormaPago.setItems(FXCollections.observableArrayList(FormaPago.values()));
    }

    private void configurarTablaDetalles() {
        // Producto: mostramos nombre del producto en el detalle
        colProducto.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createStringBinding(() -> cellData.getValue().getNombreProducto()));

        // Cantidad: entero
        colCantidad.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getCantidad()).asObject());

        // Precio unitario: BigDecimal formateado
        colPrecio.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getPrecioUnitario()));
        colPrecio.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal precio, boolean empty) {
                super.updateItem(precio, empty);
                setText(empty || precio == null ? null : formatoMoneda.format(precio));
            }
        });

        // Subtotal: BigDecimal formateado
        colSubtotal.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getSubtotal()));
        colSubtotal.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal subtotal, boolean empty) {
                super.updateItem(subtotal, empty);
                setText(empty || subtotal == null ? null : formatoMoneda.format(subtotal));
            }
        });

        // Acción: botón eliminar
        colAccion.setCellValueFactory(param -> new ReadOnlyObjectWrapper<>(param.getValue()));
        colAccion.setCellFactory(param -> new TableCell<>() {
            private final Button btnEliminar = new Button("Eliminar");
            {
                btnEliminar.setOnAction(event -> {
                    DetalleVenta detalle = getTableView().getItems().get(getIndex());
                    confirmarYEliminarDetalle(detalle);
                });
            }
            @Override
            protected void updateItem(DetalleVenta detalle, boolean empty) {
                super.updateItem(detalle, empty);
                setGraphic(empty ? null : btnEliminar);
            }
        });

        tablaDetalles.setItems(detallesVenta);
    }

    private void configurarEventos() {
        // Enter en cédula cliente busca el cliente
        txtCedulaCliente.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) buscarClientePorCedula();
        });

        // Enter en cédula usuario busca el usuario
        txtCedulaUsuario.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) buscarUsuarioPorCedula();
        });

        // Enter en cantidad agrega el detalle
        txtCantidad.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) onAgregarDetalle();
        });

        // Enter en efectivo calcula cambio
        txtEfectivoRecibido.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) onCalcularCambio();
        });
    }

    // ------------------------
    // Búsqueda de cliente/usuario
    // ------------------------
    @FXML
    public void buscarClientePorCedula() {
        String cedula = txtCedulaCliente.getText().trim();
        if (cedula.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Debe ingresar una cédula para buscar.");
            return;
        }

        clienteSeleccionado = clienteController.buscarPorIdentificacion(cedula);

        if (clienteSeleccionado != null) {
            lblNombreCliente.setText("Cliente: " + clienteSeleccionado.getNombre() + " " + clienteSeleccionado.getApellido());
        } else {
            // Asignar consumidor final si no existe
            clienteSeleccionado = clienteController.obtenerClienteGenerico();
            if (clienteSeleccionado != null) {
                lblNombreCliente.setText("Cliente: " + clienteSeleccionado.getNombre() + " (CF)");
                mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente no encontrado", "Se asignará 'Consumidor Final' para la venta.");
            } else {
                lblNombreCliente.setText("Cliente: ---");
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se encontró el cliente genérico. Contacte al administrador.");
            }
        }
    }

    @FXML
    public void buscarUsuarioPorCedula() {
        String cedula = txtCedulaUsuario.getText().trim();
        if (cedula.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Debe ingresar una cédula para buscar.");
            return;
        }

        usuarioSeleccionado = usuarioController.buscarPorIdentificacion(cedula);
        if (usuarioSeleccionado != null) {
            lblNombreUsuario.setText("Usuario: " + usuarioSeleccionado.getNombre() + " " + usuarioSeleccionado.getApellido());
        } else {
            lblNombreUsuario.setText("Usuario: no encontrado");
            mostrarAlerta(Alert.AlertType.ERROR, "Usuario no encontrado", "Debe ingresar una cédula válida de un usuario registrado.");
        }
    }

    // ------------------------
    // Agregar detalle
    // ------------------------
    @FXML
    public void onAgregarDetalle() {
        Producto producto = comboProducto.getValue();
        String cantidadTexto = txtCantidad.getText().trim();

        if (producto == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Producto no seleccionado", "Debe seleccionar un producto.");
            return;
        }
        if (cantidadTexto.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cantidad vacía", "Debe ingresar la cantidad.");
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadTexto);
            if (cantidad <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida", "La cantidad debe ser mayor a cero.");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Cantidad inválida", "Debe ingresar un número entero para la cantidad.");
            return;
        }

        // Si ya existe el producto en la lista, sumamos cantidades
        DetalleVenta existente = detallesVenta.stream()
                .filter(d -> d.getProductoId().equals(producto.getId()))
                .findFirst().orElse(null);

        int cantidadTotal = (existente != null) ? existente.getCantidad() + cantidad : cantidad;

        // Comprobación rápida de stock usando VentaController (pre-check)
        if (!ventaController.hayStockDisponible(producto.getId(), cantidadTotal)) {
            mostrarAlerta(Alert.AlertType.ERROR, "Stock insuficiente", "No hay suficiente stock para la cantidad solicitada.");
            return;
        }

        if (existente != null) {
            existente.setCantidad(cantidadTotal);
            existente.calcularSubtotal();
            tablaDetalles.refresh();
        } else {
            DetalleVenta detalle = new DetalleVenta();
            detalle.setProductoId(producto.getId());
            detalle.setNombreProducto(producto.getNombre());
            // Producto.getPrecio() es double en tu modelo → convertir a BigDecimal
            detalle.setPrecioUnitario(BigDecimal.valueOf(producto.getPrecio()));
            detalle.setCantidad(cantidad);
            detalle.calcularSubtotal();
            detallesVenta.add(detalle);
        }

        // limpiar inputs
        txtCantidad.clear();
        comboProducto.getSelectionModel().clearSelection();
        comboProducto.requestFocus();
    }

    // ------------------------
    // Calcular cambio
    // ------------------------
    @FXML
    public void onCalcularCambio() {
        try {
            BigDecimal totalVenta = detallesVenta.stream()
                    .map(DetalleVenta::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal efectivoRecibido = new BigDecimal(txtEfectivoRecibido.getText().trim());

            if (efectivoRecibido.compareTo(totalVenta) < 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Efectivo insuficiente", "El efectivo recibido no cubre el total de la venta.");
                lblCambio.setText("");
            } else {
                BigDecimal cambio = efectivoRecibido.subtract(totalVenta);
                lblCambio.setText("Cambio: " + formatoMoneda.format(cambio));
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Ingrese un valor válido para el efectivo recibido.");
            lblCambio.setText("");
        }
    }

    // ------------------------
    // Registrar venta (invoca a VentaController)
    // ------------------------
    @FXML
    public void onRegistrarVenta() {
        // Validaciones básicas
        if (usuarioSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Usuario requerido", "Debe buscar un usuario válido antes de registrar la venta.");
            return;
        }
        if (comboFormaPago.getValue() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Forma de pago requerida", "Debe seleccionar una forma de pago.");
            return;
        }
        if (detallesVenta.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin productos", "Debe agregar al menos un producto para registrar la venta.");
            return;
        }

        // Validar pago según forma
        BigDecimal pagoRecibido = BigDecimal.ZERO;
        boolean pagada = false;
        FormaPago forma = comboFormaPago.getValue();

        if (forma == FormaPago.EFECTIVO) {
            if (txtEfectivoRecibido.getText().isBlank()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Efectivo requerido", "Debe ingresar el efectivo recibido.");
                return;
            }
            try {
                pagoRecibido = new BigDecimal(txtEfectivoRecibido.getText().trim());
            } catch (NumberFormatException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "Debe ingresar un valor numérico válido para el efectivo recibido.");
                return;
            }
            BigDecimal totalVenta = detallesVenta.stream().map(DetalleVenta::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (pagoRecibido.compareTo(totalVenta) < 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Efectivo insuficiente", "El efectivo recibido no cubre el total de la venta.");
                return;
            }
            pagada = true; // pago en efectivo -> pagada
        } else if (forma == FormaPago.CREDITO) {
            // venta a crédito: no hay pago recibido ahora
            pagoRecibido = BigDecimal.ZERO;
            pagada = false;
        } else if (forma == FormaPago.NEQUI) {
            // Si quieres validar Nequi (ej: verificar referencia) hazlo aquí.
            // Por defecto lo marcamos como pagada y almacenamos pagoRecibido = total.
            BigDecimal totalVenta = detallesVenta.stream().map(DetalleVenta::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            pagoRecibido = totalVenta;
            pagada = true;
        }

        // Construir objeto Venta
        Venta venta = new Venta();
        venta.setClienteId(clienteSeleccionado != null ? clienteSeleccionado.getId() : null);
        venta.setUsuarioId(usuarioSeleccionado.getId());
        venta.setFormaPago(forma);
        venta.setPagada(pagada);
        venta.setPagoRecibido(pagoRecibido);
        venta.setDetalles(FXCollections.observableArrayList(detallesVenta));

        // Bloquear botón para evitar doble envío
        if (btnRegistrarVenta != null) btnRegistrarVenta.setDisable(true);

        boolean exito = ventaController.registrarVenta(venta);

        if (btnRegistrarVenta != null) btnRegistrarVenta.setDisable(false);

        if (exito) {
            // Intentar enviar factura por WhatsApp (no crítico)
            try { ventaController.enviarFacturaWhatsApp(venta); } catch (Exception ignored) {}

            mostrarAlerta(Alert.AlertType.INFORMATION, "Venta exitosa", "La venta fue registrada correctamente.");
            limpiarFormulario();
            // refrescar productos porque el stock pudo cambiar
            cargarProductosYFormasPago();
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Ocurrió un error al registrar la venta. Revise los datos y el stock.");
        }
    }

    // ------------------------
    // Limpiar formulario
    // ------------------------
    @FXML
    public void onLimpiarFormulario() { limpiarFormulario(); }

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
        txtEfectivoRecibido.clear();
        lblCambio.setText("");
        actualizarTotal();

        txtEfectivoRecibido.setDisable(true);
        txtEfectivoRecibido.setVisible(false);
        lblCambio.setVisible(false);
        btnCalcularCambio.setDisable(true);
        btnCalcularCambio.setVisible(false);
    }

    // ------------------------
    // Utilitarios
    // ------------------------
    private void actualizarTotal() {
        BigDecimal total = detallesVenta.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        lblTotal.setText(formatoMoneda.format(total));
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void confirmarYEliminarDetalle(DetalleVenta detalle) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Está seguro de eliminar el producto \"" + detalle.getNombreProducto() + "\" de la lista?");
        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            detallesVenta.remove(detalle);
        }
    }


}


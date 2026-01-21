package com.minimarket.app.vista;

import com.minimarket.app.controlador.FacturaController;
import com.minimarket.app.dao.ClienteDAO;
import com.minimarket.app.modelo.Cliente;
import com.minimarket.app.modelo.Factura;
import com.minimarket.app.modelo.TipoFactura;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FacturaVistaController {

    // DAO y Controlador para manejar datos y lógica
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final FacturaController facturaController = new FacturaController();

    // Listas observables para manejar datos en la interfaz
    private final ObservableList<Factura> facturas = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    // Componentes de la UI vinculados con FXML
    @FXML private TableView<Factura> tablaFacturas;
    @FXML private TableColumn<Factura, Integer> colId;
    @FXML private TableColumn<Factura, String> colFecha; // Fecha como texto formateado
    @FXML private TableColumn<Factura, Double> colTotal;
    @FXML private TableColumn<Factura, TipoFactura> colTipo;
    @FXML private TableColumn<Factura, String> colNombreCliente;
    @FXML private VBox formularioRegistro;

    @FXML private DatePicker dpFecha;
    @FXML private TextField txtTotal;
    @FXML private ComboBox<TipoFactura> cmbTipoNuevaFactura;
    @FXML private ComboBox<Cliente> cmbClientes;

    @FXML private ComboBox<TipoFactura> cmbTipoFactura;
    @FXML private DatePicker dpDesde, dpHasta;
    @FXML private TextField txtBuscarPorId;

    @FXML
    public void initialize() {
        // Al iniciar, ocultamos el formulario de registro
        formularioRegistro.setVisible(false);
        formularioRegistro.setManaged(false);

        // Configuramos las columnas de la tabla y cargamos datos
        configurarColumnasTabla();
        inicializarFiltrosYFormulario();
        cargarFacturas();
    }

    // Inicializa combos y listas de clientes para el formulario y filtros
    private void inicializarFiltrosYFormulario() {
        cmbTipoFactura.setItems(FXCollections.observableArrayList(TipoFactura.values()));
        cmbTipoNuevaFactura.setItems(FXCollections.observableArrayList(TipoFactura.values()));

        try {
            clientes.setAll(clienteDAO.obtenerTodos()); // Carga clientes desde BD
            cmbClientes.setItems(clientes);
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudieron cargar los clientes.");
        }
    }

    // Configura cómo se muestran los datos en cada columna de la tabla
    private void configurarColumnasTabla() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Columna ID factura
        colId.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getIdFactura()).asObject()
        );

        // Columna fecha con formato legible
        colFecha.setCellValueFactory(cell -> {
            var fecha = cell.getValue().getFecha();
            String texto = (fecha != null) ? fecha.format(formato) : "";
            return new SimpleStringProperty(texto);
        });

        // Columna total, convertimos BigDecimal a double para la tabla
        colTotal.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleDoubleProperty(cell.getValue().getTotal().doubleValue()).asObject()
        );

        // Tipo de factura (enum)
        colTipo.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getTipo())
        );

        // Nombre completo del cliente o "Sin cliente" si es null
        colNombreCliente.setCellValueFactory(cell -> {
            Cliente cliente = cell.getValue().getCliente();
            String nombre = (cliente != null) ? cliente.getNombre() + " " + cliente.getApellido() : "Sin cliente";
            return new SimpleStringProperty(nombre);
        });
    }

    // Carga todas las facturas desde la base de datos y actualiza la tabla
    private void cargarFacturas() {
        try {
            List<Factura> lista = facturaController.listarFacturas();
            facturas.setAll(lista);
            tablaFacturas.setItems(facturas);
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudieron cargar las facturas.");
        }
    }

    // Evento para guardar una nueva factura
    @FXML
    private void onGuardarFactura() {
        try {
            LocalDate fecha = dpFecha.getValue();
            String totalStr = txtTotal.getText();
            TipoFactura tipo = cmbTipoNuevaFactura.getValue();
            Cliente clienteSeleccionado = cmbClientes.getValue();

            // Validar que los campos obligatorios no estén vacíos
            if (fecha == null || totalStr == null || totalStr.isBlank() || tipo == null || clienteSeleccionado == null) {
                mostrarAlerta("Validación", "Todos los campos son obligatorios.");
                return;
            }

            // Convertir total a BigDecimal y validar que sea positivo
            java.math.BigDecimal total;
            try {
                total = new java.math.BigDecimal(totalStr);
                if (total.compareTo(java.math.BigDecimal.ZERO) <= 0) {
                    mostrarAlerta("Validación", "El total debe ser mayor a cero.");
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "Total inválido. Ingresa un número válido.");
                return;
            }

            // Crear objeto factura con datos del formulario
            Factura nueva = new Factura();
            nueva.setFecha(fecha); // Nota: aquí es LocalDate, no LocalDateTime
            nueva.setTotal(total);
            nueva.setTipo(tipo);
            nueva.setIdCliente(clienteSeleccionado.getId());

            // Registrar factura vía controlador
            boolean exito = facturaController.registrarFactura(nueva, clienteSeleccionado.getIdentificacion());

            if (exito) {
                mostrarAlerta("Éxito", "Factura registrada correctamente.");
                cargarFacturas();  // Recargar tabla con datos nuevos
                limpiarFormulario();
            } else {
                mostrarAlerta("Error", "No se pudo guardar la factura.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error inesperado", e.getMessage());
        }
    }

    // Filtra facturas según tipo y rango de fechas
    @FXML
    private void onFiltrarFacturas() {
        try {
            TipoFactura tipo = cmbTipoFactura.getValue();
            LocalDate desde = dpDesde.getValue();
            LocalDate hasta = dpHasta.getValue();

            List<Factura> lista = facturaController.listarFacturas();

            // Filtrar por tipo si está seleccionado
            if (tipo != null) {
                lista = lista.stream()
                        .filter(f -> f.getTipo() == tipo)
                        .toList();
            }

            // Filtrar por rango de fechas si ambos están seleccionados
            if (desde != null && hasta != null) {
                lista = lista.stream()
                        .filter(f -> {
                            LocalDate fechaFactura = f.getFecha();
                            return (!fechaFactura.isBefore(desde) && !fechaFactura.isAfter(hasta));
                        })
                        .toList();
            }

            facturas.setAll(lista);
            tablaFacturas.setItems(facturas);

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo aplicar el filtro.");
        }
    }

    // Enviar mensaje de WhatsApp con detalles de la factura al cliente
    @FXML
    private void onEnviarWhatsApp() {
        Factura factura = tablaFacturas.getSelectionModel().getSelectedItem();
        if (factura == null) {
            mostrarAlerta("Selecciona una factura", "Por favor selecciona una factura.");
            return;
        }

        try {
            Cliente cliente = factura.getCliente();
            if (cliente == null || cliente.getTelefono() == null || cliente.getTelefono().isBlank()) {
                mostrarAlerta("Teléfono no válido", "El cliente no tiene número registrado.");
                return;
            }

            // Crear mensaje personalizado
            String mensaje = "Hola " + cliente.getNombre() + " " + cliente.getApellido() +
                    ", gracias por tu compra. Tu factura #" + factura.getIdFactura() +
                    " por $" + factura.getTotal() + " fue emitida el " +
                    factura.getFecha().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".";

            // Codificar mensaje para URL
            String mensajeCodificado = URLEncoder.encode(mensaje, StandardCharsets.UTF_8);
            String url = "https://wa.me/" + cliente.getTelefono() + "?text=" + mensajeCodificado;

            // Abrir navegador con enlace a WhatsApp Web
            Desktop.getDesktop().browse(new URI(url));

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo enviar el mensaje.");
        }
    }

    // Limpia todos los campos del formulario para nuevo registro
    private void limpiarFormulario() {
        dpFecha.setValue(null);
        txtTotal.clear();
        cmbTipoNuevaFactura.setValue(null);
        cmbClientes.setValue(null);
    }

    // Muestra una alerta de información con título y mensaje
    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // Buscar factura por ID
    @FXML
    private void onBuscarPorId() {
        try {
            String idTexto = txtBuscarPorId.getText();
            if (idTexto == null || idTexto.isBlank()) {
                mostrarAlerta("Validación", "Por favor ingrese un ID para buscar.");
                return;
            }

            int id = Integer.parseInt(idTexto);
            Factura factura = facturaController.buscarFacturaPorId(id);

            if (factura != null) {
                facturas.setAll(factura);
            } else {
                facturas.clear();
                mostrarAlerta("Sin resultados", "No se encontró una factura con ID: " + id);
            }

            tablaFacturas.setItems(facturas);

        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "ID inválido. Debe ser un número entero.");
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo buscar la factura: " + e.getMessage());
        }
    }

    // Mostrar todas las facturas sin filtros y limpiar campo búsqueda
    @FXML
    private void onMostrarTodo() {
        cargarFacturas();
        txtBuscarPorId.clear();
    }
}

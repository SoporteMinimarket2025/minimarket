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
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public class FacturaVistaController {

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final FacturaController facturaController = new FacturaController();
    private final ObservableList<Factura> facturas = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    @FXML private TableView<Factura> tablaFacturas;
    @FXML private TableColumn<Factura, Integer> colId;
    @FXML private TableColumn<Factura, Date> colFecha;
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
    @FXML private TextField txtOculto;

    @FXML
    public void initialize() {
        formularioRegistro.setVisible(false);
        formularioRegistro.setManaged(false); // evita que ocupe espacio

        configurarColumnasTabla();
        inicializarFiltrosYFormulario();
        cargarFacturas();
    }

    private void inicializarFiltrosYFormulario() {
        cmbTipoFactura.setItems(FXCollections.observableArrayList(TipoFactura.values()));
        cmbTipoNuevaFactura.setItems(FXCollections.observableArrayList(TipoFactura.values()));

        try {
            clientes.setAll(clienteDAO.obtenerTodos());
            cmbClientes.setItems(clientes);
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudieron cargar los clientes.");
        }
    }

    private void configurarColumnasTabla() {
        colId.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getIdFactura()).asObject());
        colFecha.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getFecha()));
        colTotal.setCellValueFactory(cell -> new javafx.beans.property.SimpleDoubleProperty(cell.getValue().getTotal()).asObject());
        colTipo.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getTipo()));
        colNombreCliente.setCellValueFactory(cell -> {
            Cliente cliente = cell.getValue().getCliente();
            String nombre = (cliente != null) ? cliente.getNombre() + " " + cliente.getApellido() : "Sin cliente";
            return new SimpleStringProperty(nombre);
        });
    }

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

    @FXML
    private void onGuardarFactura() {
        try {
            LocalDate fecha = dpFecha.getValue();
            String totalStr = txtTotal.getText();
            TipoFactura tipo = cmbTipoNuevaFactura.getValue();
            Cliente clienteSeleccionado = cmbClientes.getValue();

            if (fecha == null || totalStr == null || totalStr.isBlank() || tipo == null || clienteSeleccionado == null) {
                mostrarAlerta("Validación", "Todos los campos del formulario son obligatorios.");
                return;
            }

            double total;
            try {
                total = Double.parseDouble(totalStr);
                if (total <= 0) {
                    mostrarAlerta("Validación", "El total debe ser mayor a cero.");
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "Total inválido. Ingresa un número válido.");
                return;
            }

            Factura nueva = new Factura();
            nueva.setFecha(Date.valueOf(fecha));
            nueva.setTotal(total);
            nueva.setTipo(tipo);
            nueva.setIdCliente(clienteSeleccionado.getId());

            boolean exito = facturaController.registrarFactura(nueva);

            if (exito) {
                mostrarAlerta("Éxito", "Factura registrada correctamente.");
                cargarFacturas();
                limpiarFormulario();
            } else {
                mostrarAlerta("Error", "No se pudo guardar la factura.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error inesperado", "Ocurrió un error al guardar la factura: " + e.getMessage());
        }
    }

    @FXML
    private void onFiltrarFacturas() {
        try {
            TipoFactura tipo = cmbTipoFactura.getValue();
            LocalDate desde = dpDesde.getValue();
            LocalDate hasta = dpHasta.getValue();

            List<Factura> lista = facturaController.listarFacturas();

            if (tipo != null) {
                lista = lista.stream()
                        .filter(f -> f.getTipo() == tipo)
                        .toList();
            }

            if (desde != null && hasta != null) {
                lista = lista.stream()
                        .filter(f -> {
                            Date fecha = f.getFecha();
                            return !fecha.before(Date.valueOf(desde)) && !fecha.after(Date.valueOf(hasta));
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

            String mensaje = "Hola " + cliente.getNombre() + " " + cliente.getApellido() +
                    ", gracias por tu compra. Tu factura #" + factura.getIdFactura() +
                    " por $" + factura.getTotal() + " fue emitida el " + factura.getFecha() + ".";

            String mensajeCodificado = URLEncoder.encode(mensaje, StandardCharsets.UTF_8);
            String url = "https://wa.me/" + cliente.getTelefono() + "?text=" + mensajeCodificado;

            Desktop.getDesktop().browse(new URI(url));

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo enviar el mensaje.");
        }
    }

    private void limpiarFormulario() {
        dpFecha.setValue(null);
        txtTotal.clear();
        cmbTipoNuevaFactura.setValue(null);
        cmbClientes.setValue(null);
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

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

    @FXML
    private void onMostrarTodo() {
        cargarFacturas();
        txtBuscarPorId.clear(); // opcional: limpiar campo de búsqueda
    }
}

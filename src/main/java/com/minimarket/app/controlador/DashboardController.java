package com.minimarket.app.controlador;

import com.minimarket.app.dao.DashboardDAO;
import com.minimarket.app.dao.DashboardDAO.ProductoDashboard;
import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.util.CierreCajaPDF;
import com.minimarket.app.util.Sesion;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Controlador del Dashboard
 * Muestra métricas de ventas, tabla de productos más vendidos y gráfico de barras.
 * Además contiene la acción para el botón "Cierre de Caja".
 */
public class DashboardController implements Initializable {

    // ======================= MÉTRICAS =======================
    @FXML private Label lblVentasHoy;
    @FXML private Label lblCantidadVentas;
    @FXML private Label lblClientes;

    // ======================= MENSAJES UX =======================
    @FXML private Label lblSinProductos;
    @FXML private Label lblSinVentas;

    // ======================= TABLA =======================
    @FXML private TableView<ProductoDashboard> tablaProductos;
    @FXML private TableColumn<ProductoDashboard, String> colProducto;
    @FXML private TableColumn<ProductoDashboard, Integer> colCantidad;
    @FXML private TableColumn<ProductoDashboard, Double> colTotal;

    // ======================= GRÁFICO =======================
    @FXML private BarChart<String, Number> graficoVentas;
    @FXML private CategoryAxis ejeX;
    @FXML private NumberAxis ejeY;

    // DAO para obtener los datos del dashboard
    private final DashboardDAO dao = new DashboardDAO();

    // Formateador para moneda local (puedes cambiar el locale según tu país)
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    /**
     * Inicializa el controlador y carga todos los datos iniciales.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cargarMetricas();
        configurarTabla();
        cargarTabla();
        cargarGrafico();
        validarTabla();
        validarGrafico();
    }

    // ======================================================
    // MÉTODOS DE MÉTRICAS
    // ======================================================

    /**
     * Carga las métricas principales en los labels.
     */
    private void cargarMetricas() {
        double ventasNetas = dao.ventasNetasHoy();

        // Formatear el valor como moneda local
        lblVentasHoy.setText(formatoMoneda.format(ventasNetas));
        lblCantidadVentas.setText(String.valueOf(dao.cantidadVentasHoy()));
        lblClientes.setText(String.valueOf(dao.clientesActivos()));
    }

    // ======================================================
    // MÉTODOS DE TABLA
    // ======================================================

    /**
     * Configura las columnas de la tabla con las propiedades de ProductoDashboard.
     */
    private void configurarTabla() {
        colProducto.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
    }

    /**
     * Carga los datos de productos más vendidos a la tabla.
     */
    private void cargarTabla() {
        ObservableList<ProductoDashboard> datos =
                FXCollections.observableArrayList(dao.productosMasVendidos());

        tablaProductos.setItems(datos);
    }

    /**
     * Valida si la tabla tiene datos y muestra u oculta mensajes y la tabla misma.
     */
    private void validarTabla() {
        boolean sinDatos = tablaProductos.getItems().isEmpty();

        tablaProductos.setVisible(!sinDatos);
        tablaProductos.setManaged(!sinDatos);
        lblSinProductos.setVisible(sinDatos);
    }

    // ======================================================
    // MÉTODOS DE GRÁFICO
    // ======================================================

    /**
     * Carga los datos de productos más vendidos en el gráfico de barras.
     */
    private void cargarGrafico() {
        graficoVentas.getData().clear();

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Productos más vendidos");

        for (ProductoDashboard p : dao.productosMasVendidos()) {
            serie.getData().add(new XYChart.Data<>(p.getNombre(), p.getCantidad()));
        }

        if (!serie.getData().isEmpty()) {
            graficoVentas.getData().add(serie);
        }
    }

    /**
     * Valida si el gráfico tiene datos y muestra u oculta mensajes y el gráfico.
     */
    private void validarGrafico() {
        boolean sinDatos = graficoVentas.getData().isEmpty();

        graficoVentas.setVisible(!sinDatos);
        graficoVentas.setManaged(!sinDatos);
        lblSinVentas.setVisible(sinDatos);
    }

    // ======================================================
    // MÉTODO PARA CIERRE DE CAJA (BOTÓN)
    // ======================================================

    /**
     * Método que se ejecuta al hacer clic en el botón "Cierre de Caja".
     * Valida que el usuario sea admin, luego genera el PDF.
     */
    @FXML
    private void onGenerarCierreCaja(ActionEvent event) {
        try {
            Usuario usuario = Sesion.getUsuarioActual();
            String nombreUsuario = (usuario != null) ? usuario.getNombre() : "Admin";

            if (!Sesion.esAdmin()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Acceso Denegado");
                alert.setHeaderText(null);
                alert.setContentText("Solo el usuario ADMIN puede generar el cierre de caja.");
                alert.showAndWait();
                return;
            }

            // Generar PDF
            CierreCajaPDF.generar(nombreUsuario);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Cierre de Caja");
            alert.setHeaderText(null);
            alert.setContentText("El PDF de cierre de caja se generó correctamente.");
            alert.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Hubo un error al generar el PDF de cierre de caja.");
            alert.showAndWait();
        }
    }
}

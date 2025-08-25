package com.minimarket.app.vista;

import com.minimarket.app.controlador.ClienteController;
import com.minimarket.app.controlador.CuentaController;
import com.minimarket.app.controlador.MovimientoCuentaController;
import com.minimarket.app.modelo.Cliente;
import com.minimarket.app.modelo.Cuenta;
import com.minimarket.app.modelo.MovimientoCuenta;
import com.minimarket.app.modelo.TipoMovimiento;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

public class CuentaVistaController {

    @FXML
    private TextField txtIdentificacion;
    @FXML
    private ComboBox<String> cbxTipoMovimiento;
    @FXML
    private TableView<MovimientoCuenta> tblMovimientos;
    @FXML
    private TableColumn<MovimientoCuenta, String> colTipo;
    @FXML
    private TableColumn<MovimientoCuenta, Number> colMonto;
    @FXML
    private TableColumn<MovimientoCuenta, String> colFecha;
    @FXML
    private Label lblResultado;

    private final ClienteController clienteController = new ClienteController();
    private final CuentaController cuentaController = new CuentaController();
    private final MovimientoCuentaController movimientoController = new MovimientoCuentaController();

    @FXML
    public void initialize() {
        cbxTipoMovimiento.getItems().addAll("CREDITO", "ABONO");

        colTipo.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getTipo().toString()));
        colMonto.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getMonto()));
        colFecha.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getFecha().toString()));
    }

    @FXML
    public void onBuscarCuenta() {
        String identificacion = txtIdentificacion.getText();
        String tipoSeleccionado = cbxTipoMovimiento.getValue();

        if (identificacion.isEmpty()) {
            lblResultado.setText("Ingrese una identificación.");
            return;
        }

        Cliente cliente = clienteController.buscarPorIdentificacion(identificacion);
        if (cliente == null) {
            lblResultado.setText("Cliente no encontrado.");
            return;
        }

        Cuenta cuenta = cuentaController.obtenerCuentaPorCliente(cliente.getId());
        if (cuenta == null) {
            lblResultado.setText("Cuenta no encontrada.");
            return;
        }

        List<MovimientoCuenta> movimientos = movimientoController.obtenerPorCuentaId(cuenta.getIdCuenta());

        if (tipoSeleccionado != null) {
            try {
                TipoMovimiento tipoFiltro = TipoMovimiento.valueOf(tipoSeleccionado.toUpperCase());
                movimientos = movimientos.stream()
                        .filter(m -> m.getTipo() == tipoFiltro)
                        .collect(Collectors.toList());
            } catch (IllegalArgumentException e) {
                lblResultado.setText("Tipo de movimiento inválido.");
                return;
            }
        }

        ObservableList<MovimientoCuenta> data = FXCollections.observableArrayList(movimientos);
        tblMovimientos.setItems(data);

        lblResultado.setText("Se encontraron " + movimientos.size() + " movimientos.");
    }
}

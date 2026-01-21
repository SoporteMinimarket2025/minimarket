package com.minimarket.app.vista;

import com.minimarket.app.controlador.CategoriaController;
import com.minimarket.app.modelo.Categoria;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CategoriaVistaController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtBuscar;
    @FXML private ListView<Categoria> listaCategorias;
    private final CategoriaController categoriaController = new CategoriaController();
    private Categoria categoriaSeleccionada = null;

    @FXML
    public void initialize() {
        cargarCategorias();
        listaCategorias.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Categoria item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNombre());
            }
        });
        listaCategorias.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            categoriaSeleccionada = newVal;
            txtNombre.setText(newVal != null ? newVal.getNombre() : "");
        });
    }

    private void cargarCategorias() {
        ObservableList<Categoria> categorias = FXCollections.observableArrayList(categoriaController.obtenerTodasLasCategorias());
        listaCategorias.setItems(categorias);
    }

    @FXML
    private void onAgregar() {
        try {
            categoriaController.agregarCategoria(txtNombre.getText());
            cargarCategorias();
            limpiar();
        } catch (Exception e) {
            mostrarAlerta("Error", e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        if (categoriaSeleccionada == null) {
            mostrarAlerta("Aviso", "Selecciona una categoría");
            return;
        }
        try {
            // Usar el id y el nuevo nombre para actualizar
            categoriaController.actualizarCategoria(categoriaSeleccionada.getId(), txtNombre.getText());
            cargarCategorias();
            limpiar();
        } catch (Exception e) {
            mostrarAlerta("Error", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        if (categoriaSeleccionada == null) {
            mostrarAlerta("Aviso", "Selecciona una categoría");
            return;
        }
        try {
            // Usar el id para eliminar
            categoriaController.eliminarCategoria(categoriaSeleccionada.getId());
            cargarCategorias();
            limpiar();
        } catch (Exception e) {
            mostrarAlerta("Error", e.getMessage());
        }
    }

    private void limpiar() {
        txtNombre.clear();
        txtBuscar.clear();
        listaCategorias.getSelectionModel().clearSelection();
        categoriaSeleccionada = null;
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    @FXML
    private void onBuscar() {
        String filtro = txtBuscar.getText().trim();
        if (filtro.isEmpty()) {
            cargarCategorias();
            return;
        }
        var resultados = categoriaController.obtenerTodasLasCategorias().stream()
                .filter(c -> c.getNombre().toLowerCase().contains(filtro.toLowerCase()))
                .toList();
        listaCategorias.setItems(FXCollections.observableArrayList(resultados));
    }

    @FXML
    private void onLimpiar() {
        limpiar();
        cargarCategorias();
    }
}

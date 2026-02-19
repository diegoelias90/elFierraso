package sv.elfierraso.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import sv.elfierraso.model.Ventas;
import sv.elfierraso.service.VentaService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class VentaController {

    @FXML private BorderPane root;

    @FXML private TableView<Ventas> tablaVentas;
    @FXML private TableColumn<Ventas, Number> colId;
    @FXML private TableColumn<Ventas, String> colProducto;
    @FXML private TableColumn<Ventas, Number> colCantidad;
    @FXML private TableColumn<Ventas, Number> colTotal;
    @FXML private TableColumn<Ventas, String> colFecha;

    @FXML private TextField txtProducto;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtTotal;
    @FXML private TextField txtFecha;

    @FXML private Button btnAgregar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnRefresh;

    @FXML private ProgressIndicator loading;

    private final VentaService service = new VentaService();
    private final ObservableList<Ventas> data = FXCollections.observableArrayList();

    private Ventas ventaSeleccionada = null;

    @FXML
    public void initialize() {

        colId.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()));

        colProducto.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getProducto()));

        colCantidad.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getCantidad()));

        colTotal.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(c.getValue().getTotal()));

        colFecha.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getFecha().toString()));

        tablaVentas.setItems(data);

        tablaVentas.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                ventaSeleccionada = newV;
                txtProducto.setText(newV.getProducto());
                txtCantidad.setText(String.valueOf(newV.getCantidad()));
                txtTotal.setText(String.valueOf(newV.getTotal()));
                txtFecha.setText(newV.getFecha().toString());
            }
        });

        loadVentas();
    }

    private void loadVentas() {

        loading.setVisible(true);

        Task<List<Ventas>> task = new Task<>() {
            @Override
            protected List<Ventas> call() throws Exception {
                return service.getAll();
            }
        };

        task.setOnSucceeded(e -> {
            data.setAll(task.getValue());
            loading.setVisible(false);
        });

        task.setOnFailed(e -> {
            loading.setVisible(false);
            showError("Error cargando ventas");
        });

        new Thread(task).start();
    }

    /* ---------- POST ---------- */

    @FXML
    public void onAgregar() {

        try {

            Ventas v = new Ventas();
            v.setProducto(txtProducto.getText());
            v.setCantidad(Integer.parseInt(txtCantidad.getText()));
            v.setTotal(Double.parseDouble(txtTotal.getText()));
            v.setFecha(LocalDate.parse(txtFecha.getText()));


            loading.setVisible(true);

            Task<Void> task = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    service.create(v);
                    return null;
                }
            };

            task.setOnSucceeded(e -> {
                loading.setVisible(false);
                clearForm();
                loadVentas();
                showInfo("Venta creada");
            });

            new Thread(task).start();

        } catch (Exception ex) {
            showError("Datos inválidos");
        }
    }

    /* ---------- PATCH ---------- */

    @FXML
    public void onActualizar() {

        if (ventaSeleccionada == null) {
            showError("Seleccioná una venta");
            return;
        }

        try {

            ventaSeleccionada.setProducto(txtProducto.getText());
            ventaSeleccionada.setCantidad(Integer.parseInt(txtCantidad.getText()));
            ventaSeleccionada.setTotal(Double.parseDouble(txtTotal.getText()));
            ventaSeleccionada.setFecha(LocalDate.parse(txtFecha.getText()));

            loading.setVisible(true);

            Task<Void> task = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    service.update(ventaSeleccionada.getId(), ventaSeleccionada);
                    return null;
                }
            };

            task.setOnSucceeded(e -> {
                loading.setVisible(false);
                clearForm();
                loadVentas();
                showInfo("Venta actualizada");
            });

            new Thread(task).start();

        } catch (Exception ex) {
            showError("Error actualizando");
        }
    }

    @FXML
    public void onEliminar() {

        Ventas sel = tablaVentas.getSelectionModel().getSelectedItem();

        if (sel == null) {
            showError("Seleccioná una venta");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText("Eliminar venta");
        confirm.setContentText("¿Eliminar ID " + sel.getId() + "?");

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isEmpty() || res.get() != ButtonType.OK) return;

        loading.setVisible(true);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                service.delete(sel.getId());
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            loading.setVisible(false);
            loadVentas();
        });

        new Thread(task).start();
    }

    @FXML
    public void onRefresh() {
        loadVentas();
    }

    private void clearForm() {
        txtProducto.clear();
        txtCantidad.clear();
        txtTotal.clear();
        txtFecha.clear();
        ventaSeleccionada = null;
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }

    private void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }

    /* ---------- NAVBAR ---------- */

    private void loadView(String fxml) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource("/sv/elfierraso/" + fxml));
            root.setCenter(view);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void goProductos() {
        loadView("productos-view.fxml");
    }

    @FXML
    public void goProveedores() {
        loadView("proveedores-view.fxml");
    }

    @FXML
    public void goVentas() {
        loadView("ventas-view.fxml");
    }
}

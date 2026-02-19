package sv.elfierraso.controller;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import sv.elfierraso.model.Producto;
import sv.elfierraso.service.ProductoService;

import java.util.List;
import java.util.Optional;

public class ProductoController {

    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, Number> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Number> colPrecio;
    @FXML private TableColumn<Producto, Number> colStock;

    @FXML private Button btnRefresh;
    @FXML private Button btnAgregar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private ProgressIndicator loading;
    @FXML private BorderPane root;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;

    private final ProductoService service = new ProductoService();
    private final ObservableList<Producto> data = FXCollections.observableArrayList();

    private Producto productoSeleccionado = null;

    @FXML
    public void initialize() {

        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getIdProducto()));
        colNombre.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNombre()));
        colPrecio.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getPrecio()));
        colStock.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getStock()));

        tabla.setItems(data);
        loading.setVisible(false);
        btnAgregar.setOnAction(e -> onAgregar());
        btnEditar.setOnAction(e -> onEditar());
        btnEliminar.setOnAction(e -> onEliminar());

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                productoSeleccionado = newV;
                txtNombre.setText(newV.getNombre());
                txtPrecio.setText(String.valueOf(newV.getPrecio()));
                txtStock.setText(String.valueOf(newV.getStock()));
            }
        });

        loadProductos();
    }

    private void loadProductos() {
        loading.setVisible(true);

        Task<List<Producto>> task = new Task<>() {
            @Override
            protected List<Producto> call() throws Exception {
                return service.getAll();
            }
        };

        task.setOnSucceeded(ev -> {
            data.setAll(task.getValue());
            loading.setVisible(false);
        });

        task.setOnFailed(ev -> {
            loading.setVisible(false);
            showError("Error cargando productos: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    @FXML
    private void onAgregar() {

        if (!validarCampos()) return;

        Producto p = new Producto();
        p.setNombre(txtNombre.getText());
        p.setPrecio(Double.parseDouble(txtPrecio.getText()));
        p.setStock(Integer.parseInt(txtStock.getText()));

        loading.setVisible(true);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                service.create(p);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            loading.setVisible(false);
            showInfo("Producto agregado");
            loadProductos();
            limpiar();
        });

        task.setOnFailed(e -> {
            loading.setVisible(false);
            showError("Error agregando: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    @FXML
    private void onEditar() {

        if (productoSeleccionado == null) {
            showError("Seleccioná un producto");
            return;
        }

        if (!validarCampos()) return;

        productoSeleccionado.setNombre(txtNombre.getText());
        productoSeleccionado.setPrecio(Double.parseDouble(txtPrecio.getText()));
        productoSeleccionado.setStock(Integer.parseInt(txtStock.getText()));

        loading.setVisible(true);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                service.update(productoSeleccionado.getIdProducto(), productoSeleccionado);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            loading.setVisible(false);
            showInfo("Producto actualizado");
            loadProductos();
            limpiar();
        });

        task.setOnFailed(e -> {
            loading.setVisible(false);
            showError("Error actualizando: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    @FXML
    private void onEliminar() {

        Producto sel = tabla.getSelectionModel().getSelectedItem();

        if (sel == null) {
            showError("Seleccioná un producto");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText("Eliminar producto");
        confirm.setContentText("¿Seguro?");
        Optional<ButtonType> res = confirm.showAndWait();

        if (res.isEmpty() || res.get() != ButtonType.OK) return;

        loading.setVisible(true);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                service.delete(sel.getIdProducto());
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            loading.setVisible(false);
            showInfo("Producto eliminado");
            loadProductos();
            limpiar();
        });

        task.setOnFailed(e -> {
            loading.setVisible(false);
            showError("Error eliminando: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    private boolean validarCampos() {

        if (txtNombre.getText().isBlank()
                || txtPrecio.getText().isBlank()
                || txtStock.getText().isBlank()) {

            showError("Completar todos los campos");
            return false;
        }

        try {
            Double.parseDouble(txtPrecio.getText());
            Integer.parseInt(txtStock.getText());
        } catch (Exception e) {
            showError("Precio o stock inválido");
            return false;
        }

        return true;
    }

    private void limpiar() {
        txtNombre.clear();
        txtPrecio.clear();
        txtStock.clear();
        productoSeleccionado = null;
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.showAndWait();
    }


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

package cl.duoc.rescategamer.controller;

import cl.duoc.rescategamer.dao.PersistenciaException;
import cl.duoc.rescategamer.model.Cliente;
import cl.duoc.rescategamer.model.Pedido;
import cl.duoc.rescategamer.repository.RescateGamerRepository;
import cl.duoc.rescategamer.view.Alertas;
import cl.duoc.rescategamer.view.Vistas;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MainController {

    private static final Locale LOCALE_CHILE = Locale.of("es", "CL");

    private final RescateGamerRepository repositorio;
    private final ObservableList<Pedido> pedidos = FXCollections.observableArrayList();
    private FilteredList<Pedido> pedidosFiltrados;

    @FXML private TextField txtBuscar;
    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colProducto;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, Integer> colPrecio;
    @FXML private Label lblResumen;
    @FXML private Button btnRegistrar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    public MainController(RescateGamerRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarFiltroYOrden();
        configurarDobleClic();
        btnEditar.disableProperty().bind(tablaPedidos.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaPedidos.getSelectionModel().selectedItemProperty().isNull());
        cargarPedidos();
    }


    @FXML
    private void registrarPedido() {
        abrirFormulario(null);
    }

    @FXML
    private void editarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void eliminarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        boolean confirmado = Alertas.confirmar("Eliminar pedido",
                "¿Eliminar el pedido " + seleccionado.getCodigo() + " (" + seleccionado.getNombreProducto()
                        + ")? Esta acción no se puede deshacer.", "Eliminar");
        if (!confirmado) {
            return;
        }
        try {
            repositorio.eliminarPedido(seleccionado.getCodigo());
            pedidos.remove(seleccionado);
        } catch (PersistenciaException e) {
            Alertas.error("No se pudo eliminar el pedido", e.getMessage());
        }
    }

    private void abrirFormulario(Pedido pedidoAEditar) {
        try {
            List<Cliente> clientes = repositorio.listarClientes();
            PedidoFormController formulario = new PedidoFormController(repositorio, clientes, pedidoAEditar);

            FXMLLoader cargador = new FXMLLoader(getClass().getResource(Vistas.FORMULARIO_PEDIDO));
            cargador.setControllerFactory(clase -> formulario);
            Parent raiz = cargador.load();

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(Vistas.hojaDeEstilos());
            Stage ventana = new Stage();
            ventana.setTitle(pedidoAEditar == null ? "Registrar pedido" : "Editar pedido " + pedidoAEditar.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaPedidos.getScene().getWindow());
            ventana.setResizable(false);
            ventana.setScene(escena);
            ventana.showAndWait();

            Pedido guardado = formulario.getPedidoGuardado();
            if (guardado != null) {
                incorporarPedido(guardado, pedidoAEditar);
            }
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el formulario", "No se pudo cargar la vista: " + e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("No se pudo abrir el formulario", e.getMessage());
        }
    }

    private void incorporarPedido(Pedido guardado, Pedido original) {
        if (original == null) {
            pedidos.add(guardado);
        } else {
            pedidos.set(pedidos.indexOf(original), guardado);
        }
        tablaPedidos.getSelectionModel().select(guardado);
    }


    private void cargarPedidos() {
        try {
            pedidos.setAll(repositorio.listarPedidos());
        } catch (PersistenciaException e) {
            Alertas.error("No se pudieron cargar los pedidos", e.getMessage());
        }
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colProducto.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreProducto()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().getNombreCompleto()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));

        colPrecio.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().calcularPrecioFinal()));
        colPrecio.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Integer monto, boolean vacio) {
                super.updateItem(monto, vacio);
                setText(vacio || monto == null ? null : formatearPesos(monto));
            }
        });
        colCodigo.prefWidthProperty().bind(tablaPedidos.widthProperty().multiply(0.09));
        colProducto.prefWidthProperty().bind(tablaPedidos.widthProperty().multiply(0.25));
        colTipo.prefWidthProperty().bind(tablaPedidos.widthProperty().multiply(0.18));
        colCliente.prefWidthProperty().bind(tablaPedidos.widthProperty().multiply(0.20));
        colEstado.prefWidthProperty().bind(tablaPedidos.widthProperty().multiply(0.14));
        colPrecio.prefWidthProperty().bind(tablaPedidos.widthProperty().multiply(0.11));
    }

    private void configurarFiltroYOrden() {
        pedidosFiltrados = new FilteredList<>(pedidos, pedido -> true);
        SortedList<Pedido> ordenados = new SortedList<>(pedidosFiltrados);
        ordenados.comparatorProperty().bind(tablaPedidos.comparatorProperty());
        tablaPedidos.setItems(ordenados);

        txtBuscar.textProperty().addListener((obs, anterior, texto) ->
                pedidosFiltrados.setPredicate(pedido -> coincide(pedido, texto)));

        pedidos.addListener((javafx.collections.ListChangeListener<Pedido>) cambio -> actualizarResumen());
        pedidosFiltrados.addListener((javafx.collections.ListChangeListener<Pedido>) cambio -> actualizarResumen());
        actualizarResumen();
    }

    private void configurarDobleClic() {
        tablaPedidos.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2) {
                editarPedido();
            }
        });
    }

    private boolean coincide(Pedido pedido, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String criterio = texto.trim().toLowerCase();
        Cliente cliente = pedido.getCliente();
        return pedido.getCodigo().toLowerCase().contains(criterio)
                || cliente.getRut().toLowerCase().contains(criterio)
                || cliente.getNombreCompleto().toLowerCase().contains(criterio)
                || cliente.getTelefono().contains(criterio);
    }

    private void actualizarResumen() {
        lblResumen.setText(pedidosFiltrados.size() + " de " + pedidos.size() + " pedidos");
    }

    private String formatearPesos(int monto) {
        return String.format(LOCALE_CHILE, "$%,d", monto);
    }
}

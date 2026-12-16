package cl.duoc.rescategamer.controller;

import cl.duoc.rescategamer.dao.PersistenciaException;
import cl.duoc.rescategamer.model.Cliente;
import cl.duoc.rescategamer.model.Condicion;
import cl.duoc.rescategamer.model.EdicionEspecial;
import cl.duoc.rescategamer.model.EstadoPedido;
import cl.duoc.rescategamer.model.FormatoEdicion;
import cl.duoc.rescategamer.model.Hardware;
import cl.duoc.rescategamer.model.JuegoFisico;
import cl.duoc.rescategamer.model.Pedido;
import cl.duoc.rescategamer.model.Plataforma;
import cl.duoc.rescategamer.model.TipoDispositivo;
import cl.duoc.rescategamer.repository.RescateGamerRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.List;

public class PedidoFormController {

    private static final String TIPO_JUEGO = "Juego físico/retro";
    private static final String TIPO_HARDWARE = "Hardware/periférico";
    private static final String TIPO_EDICION = "Edición especial";

    private final RescateGamerRepository repositorio;
    private final List<Cliente> clientes;
    private final Pedido pedidoAEditar;
    private Pedido pedidoGuardado;

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<Plataforma> cbPlataforma;
    @FXML private TextField txtPrecio;
    @FXML private ComboBox<EstadoPedido> cbEstado;

    @FXML private HBox paneJuego;
    @FXML private ComboBox<Condicion> cbCondicion;
    @FXML private TextField txtAnio;
    @FXML private HBox paneHardware;
    @FXML private ComboBox<TipoDispositivo> cbDispositivo;
    @FXML private ComboBox<Integer> cbGarantia;
    @FXML private HBox paneEdicion;
    @FXML private ComboBox<FormatoEdicion> cbFormato;
    @FXML private TextField txtUnidades;

    @FXML private ComboBox<Cliente> cbClienteExistente;
    @FXML private Button btnNuevoCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;

    @FXML private Label lblError;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    /**
     * @param clientes      clientes ya registrados, para elegir uno existente
     * @param pedidoAEditar pedido a editar, o null si se está registrando uno nuevo
     */
    public PedidoFormController(RescateGamerRepository repositorio, List<Cliente> clientes, Pedido pedidoAEditar) {
        this.repositorio = repositorio;
        this.clientes = clientes;
        this.pedidoAEditar = pedidoAEditar;
    }

    public Pedido getPedidoGuardado() {
        return pedidoGuardado;
    }

    @FXML
    private void initialize() {
        cargarOpciones();

        paneJuego.disableProperty().bind(cbTipo.valueProperty().isNotEqualTo(TIPO_JUEGO));
        paneHardware.disableProperty().bind(cbTipo.valueProperty().isNotEqualTo(TIPO_HARDWARE));
        paneEdicion.disableProperty().bind(cbTipo.valueProperty().isNotEqualTo(TIPO_EDICION));

        cbTipo.valueProperty().addListener((obs, anterior, tipo) -> sugerirPrefijo(tipo));
        cbClienteExistente.valueProperty().addListener((obs, anterior, cliente) -> mostrarCliente(cliente));


        if (pedidoAEditar == null) {
            prepararRegistro();
        } else {
            prepararEdicion();
        }
    }


    @FXML
    private void guardar() {
        lblError.setText("");
        try {
            Pedido pedido = construirPedido();
            if (pedidoAEditar == null) {
                repositorio.registrarPedido(pedido);
            } else {
                repositorio.actualizarPedido(pedido);
            }
            pedidoGuardado = pedido;
            cerrar();
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    @FXML
    private void nuevoCliente() {
        cbClienteExistente.getSelectionModel().clearSelection();
        txtRut.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        txtRut.requestFocus();
    }


    private void cargarOpciones() {
        cbTipo.setItems(FXCollections.observableArrayList(TIPO_JUEGO, TIPO_HARDWARE, TIPO_EDICION));
        cbPlataforma.setItems(FXCollections.observableArrayList(Plataforma.values()));
        cbEstado.setItems(FXCollections.observableArrayList(EstadoPedido.values()));
        cbCondicion.setItems(FXCollections.observableArrayList(Condicion.values()));
        cbDispositivo.setItems(FXCollections.observableArrayList(TipoDispositivo.values()));
        cbGarantia.setItems(FXCollections.observableArrayList(Hardware.MESES_GARANTIA_VALIDOS));
        cbFormato.setItems(FXCollections.observableArrayList(FormatoEdicion.values()));
        cbClienteExistente.setItems(FXCollections.observableArrayList(clientes));
    }

    private void prepararRegistro() {
        lblTitulo.setText("Registrar pedido");
        cbEstado.setValue(EstadoPedido.SOLICITADO);
        cbEstado.setDisable(true);
    }

    private void prepararEdicion() {
        lblTitulo.setText("Editar pedido");
        txtCodigo.setText(pedidoAEditar.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(pedidoAEditar.getNombreProducto());
        cbPlataforma.setValue(pedidoAEditar.getPlataforma());
        txtPrecio.setText(String.valueOf(pedidoAEditar.getPrecioBase()));
        cbEstado.setValue(pedidoAEditar.getEstado());
        seleccionarCliente(pedidoAEditar.getCliente());

        if (pedidoAEditar instanceof JuegoFisico juego) {
            cbTipo.setValue(TIPO_JUEGO);
            cbCondicion.setValue(juego.getCondicion());
            txtAnio.setText(String.valueOf(juego.getAnioLanzamiento()));
        } else if (pedidoAEditar instanceof Hardware hardware) {
            cbTipo.setValue(TIPO_HARDWARE);
            cbDispositivo.setValue(hardware.getTipoDispositivo());
            cbGarantia.setValue(hardware.getMesesGarantia());
        } else if (pedidoAEditar instanceof EdicionEspecial edicion) {
            cbTipo.setValue(TIPO_EDICION);
            cbFormato.setValue(edicion.getFormato());
            txtUnidades.setText(String.valueOf(edicion.getUnidades()));
        }
        cbTipo.setDisable(true);
    }

    private void seleccionarCliente(Cliente cliente) {
        for (Cliente existente : clientes) {
            if (existente.getRut().equals(cliente.getRut())) {
                cbClienteExistente.setValue(existente);
                return;
            }
        }
        mostrarCliente(cliente);
    }

    private void mostrarCliente(Cliente cliente) {
        boolean existente = cliente != null;
        if (existente) {
            txtRut.setText(cliente.getRut());
            txtNombreCliente.setText(cliente.getNombreCompleto());
            txtTelefono.setText(cliente.getTelefono());
        }
        txtRut.setDisable(existente);
        txtNombreCliente.setDisable(existente);
        txtTelefono.setDisable(existente);
    }

    private void sugerirPrefijo(String tipo) {
        if (pedidoAEditar != null || tipo == null) {
            return;
        }
        String texto = txtCodigo.getText();
        if (texto.isBlank() || texto.matches("(JF|HW|ED)-")) {
            txtCodigo.setText(prefijoDe(tipo) + "-");
        }
    }

    private String prefijoDe(String tipo) {
        return switch (tipo) {
            case TIPO_JUEGO -> JuegoFisico.PREFIJO;
            case TIPO_HARDWARE -> Hardware.PREFIJO;
            case TIPO_EDICION -> EdicionEspecial.PREFIJO;
            default -> "";
        };
    }

    private Pedido construirPedido() {
        validarCamposObligatorios();
        String tipo = cbTipo.getValue();
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText();
        Plataforma plataforma = cbPlataforma.getValue();
        int precioBase = leerEntero(txtPrecio.getText(), "precio base");
        Cliente cliente = obtenerCliente();

        Pedido pedido = switch (tipo) {
            case TIPO_JUEGO -> new JuegoFisico(codigo, nombre, plataforma, precioBase, cliente,
                    cbCondicion.getValue(), leerEntero(txtAnio.getText(), "año de lanzamiento"));
            case TIPO_HARDWARE -> new Hardware(codigo, nombre, plataforma, precioBase, cliente,
                    cbDispositivo.getValue(), cbGarantia.getValue());
            case TIPO_EDICION -> new EdicionEspecial(codigo, nombre, plataforma, precioBase, cliente,
                    cbFormato.getValue(), leerEntero(txtUnidades.getText(), "unidades de la edición"));
            default -> throw new IllegalArgumentException("Tipo de pedido no válido.");
        };
        pedido.setEstado(cbEstado.getValue());
        return pedido;
    }

    private Cliente obtenerCliente() {
        Cliente existente = cbClienteExistente.getValue();
        if (existente != null) {
            return existente;
        }
        return new Cliente(txtRut.getText().trim(), txtNombreCliente.getText(), txtTelefono.getText().trim());
    }

    private int leerEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe ser un número entero, sin puntos ni símbolos.");
        }
    }

    private void validarCamposObligatorios() {
        String tipo = cbTipo.getValue();
        exigir(tipo != null, "Debe seleccionar el tipo de pedido.");
        exigir(!txtCodigo.getText().isBlank(), "El código del pedido es obligatorio.");
        exigir(!txtNombre.getText().isBlank(), "El nombre del producto es obligatorio.");
        exigir(cbPlataforma.getValue() != null, "Debe seleccionar una plataforma.");
        exigir(!txtPrecio.getText().isBlank(), "El precio base es obligatorio.");
        switch (tipo) {
            case TIPO_JUEGO -> {
                exigir(cbCondicion.getValue() != null, "Debe seleccionar la condición del juego.");
                exigir(!txtAnio.getText().isBlank(), "El año de lanzamiento es obligatorio.");
            }
            case TIPO_HARDWARE -> {
                exigir(cbDispositivo.getValue() != null, "Debe seleccionar el tipo de dispositivo.");
                exigir(cbGarantia.getValue() != null, "Debe seleccionar los meses de garantía.");
            }
            case TIPO_EDICION -> {
                exigir(cbFormato.getValue() != null, "Debe seleccionar el formato de la edición.");
                exigir(!txtUnidades.getText().isBlank(), "Las unidades de la edición son obligatorias.");
            }
            default -> { }
        }
        exigir(cbClienteExistente.getValue() != null || !txtRut.getText().isBlank(),
                "Debe seleccionar un cliente o ingresar los datos de uno nuevo.");
    }

    private void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}

package cl.duoc.brumaaustral.controller;

import cl.duoc.brumaaustral.model.CafeGrano;
import cl.duoc.brumaaustral.model.CafeMolido;
import cl.duoc.brumaaustral.model.Capsulas;
import cl.duoc.brumaaustral.model.CatalogoCafe;
import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.model.Pedido;
import cl.duoc.brumaaustral.repository.PedidoRepository;
import cl.duoc.brumaaustral.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.stage.Stage;

import java.io.IOException;

public class PedidoFormController {

    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblInfoCliente;

    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtVariedad;
    @FXML
    private ComboBox<String> cmbOrigen;
    @FXML
    private TextField txtIntensidad;
    @FXML
    private ComboBox<String> cmbEstado;
    @FXML
    private ComboBox<Cliente> cmbCliente;
    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private TitledPane panelGrano;
    @FXML
    private TextField txtPeso;
    @FXML
    private ComboBox<String> cmbTueste;

    @FXML
    private TitledPane panelMolido;
    @FXML
    private TextField txtBolsas;
    @FXML
    private ComboBox<String> cmbMolienda;

    @FXML
    private TitledPane panelCapsulas;
    @FXML
    private TextField txtCajas;
    @FXML
    private ComboBox<String> cmbCompatibilidad;

    private PedidoRepository repositorio;
    private Pedido pedidoOriginal;
    private Pedido pedidoGuardado;

    @FXML
    private void initialize() {
        cmbOrigen.getItems().setAll(CatalogoCafe.ORIGENES);
        cmbEstado.getItems().setAll(CatalogoCafe.ESTADOS);
        cmbTipo.getItems().setAll(CatalogoCafe.TIPOS_PEDIDO);
        cmbTueste.getItems().setAll(CatalogoCafe.NIVELES_TUESTE);
        cmbMolienda.getItems().setAll(CatalogoCafe.TIPOS_MOLIENDA);
        cmbCompatibilidad.getItems().setAll(CatalogoCafe.COMPATIBILIDADES);

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> habilitarCamposDeTipo(nuevo));
        cmbCliente.valueProperty().addListener((obs, anterior, nuevo) -> mostrarInfoCliente(nuevo));
        habilitarCamposDeTipo(null);
        mostrarInfoCliente(null);
    }

    public void configurar(PedidoRepository repositorio, Pedido pedido) {
        this.repositorio = repositorio;
        this.pedidoOriginal = pedido;
        cmbCliente.getItems().setAll(repositorio.listarClientes());

        if (pedido == null) {
            lblTitulo.setText("Registrar nuevo pedido");
            txtCodigo.setText(repositorio.sugerirCodigo());
            cmbEstado.setValue(CatalogoCafe.ESTADO_RECIBIDO);
            cmbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar pedido " + pedido.getCodigo());
            cargarPedido(pedido);
        }
    }

    private void cargarPedido(Pedido pedido) {
        txtCodigo.setText(pedido.getCodigo());
        txtCodigo.setEditable(false);
        txtCodigo.setDisable(true);
        txtVariedad.setText(pedido.getVariedad());
        cmbOrigen.setValue(pedido.getOrigen());
        txtIntensidad.setText(String.valueOf(pedido.getIntensidad()));
        cmbEstado.setValue(pedido.getEstado());
        cmbCliente.setValue(pedido.getCliente());
        cmbTipo.setValue(pedido.getTipo());

        if (pedido instanceof CafeGrano grano) {
            txtPeso.setText(String.valueOf(grano.getPesoGramos()));
            cmbTueste.setValue(grano.getTueste());
        } else if (pedido instanceof CafeMolido molido) {
            txtBolsas.setText(String.valueOf(molido.getCantidadBolsas()));
            cmbMolienda.setValue(molido.getMolienda());
        } else if (pedido instanceof Capsulas capsulas) {
            txtCajas.setText(String.valueOf(capsulas.getCantidadCajas()));
            cmbCompatibilidad.setValue(capsulas.getCompatibilidad());
        }
    }

    private void habilitarCamposDeTipo(String tipo) {
        panelGrano.setDisable(!CatalogoCafe.TIPO_GRANO.equals(tipo));
        panelMolido.setDisable(!CatalogoCafe.TIPO_MOLIDO.equals(tipo));
        panelCapsulas.setDisable(!CatalogoCafe.TIPO_CAPSULAS.equals(tipo));
    }

    private void mostrarInfoCliente(Cliente cliente) {
        int limite = PedidoRepository.LIMITE_PEDIDOS_POR_CLIENTE;
        if (cliente == null) {
            lblInfoCliente.setText("Cada cliente puede tener como maximo " + limite + " pedidos.");
        } else {
            lblInfoCliente.setText("Este cliente tiene " + cliente.getCantidadPedidos() + " de " + limite + " pedidos permitidos.");
        }
    }

    @FXML
    private void onNuevoCliente() {
        try {
            ClienteFormController formulario = Navegador.abrirModal("cliente-form.fxml", "Registrar cliente",
                    txtCodigo.getScene().getWindow(),
                    (ClienteFormController controlador) -> controlador.configurar(repositorio));

            Cliente nuevo = formulario.getClienteRegistrado();
            if (nuevo != null) {
                cmbCliente.getItems().setAll(repositorio.listarClientes());
                cmbCliente.setValue(nuevo);
            }
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el formulario de cliente", e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            Pedido pedido = construirPedido();
            if (pedidoOriginal == null) {
                repositorio.registrarPedido(pedido);
            } else {
                repositorio.actualizarPedido(pedido);
            }
            pedidoGuardado = pedido;
            cerrar();
        } catch (IllegalArgumentException e) {
            Alertas.advertencia("Revise los datos del pedido", e.getMessage());
        } catch (IllegalStateException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    private Pedido construirPedido() {
        String codigo = txtCodigo.getText();
        String variedad = txtVariedad.getText();
        String origen = Validador.validarSeleccion(cmbOrigen.getValue(), "origen");
        int intensidad = Validador.validarRango(txtIntensidad.getText(),
                Pedido.INTENSIDAD_MIN, Pedido.INTENSIDAD_MAX, "intensidad");
        Cliente cliente = Validador.validarSeleccion(cmbCliente.getValue(), "cliente");
        String tipo = Validador.validarSeleccion(cmbTipo.getValue(), "tipo de pedido");
        String estado = (pedidoOriginal == null)
                ? CatalogoCafe.ESTADO_RECIBIDO
                : Validador.validarSeleccion(cmbEstado.getValue(), "estado");

        return switch (tipo) {
            case CatalogoCafe.TIPO_GRANO -> new CafeGrano(codigo, variedad, origen, intensidad, estado, cliente,
                    Validador.validarRango(txtPeso.getText(), CafeGrano.PESO_MIN, CafeGrano.PESO_MAX, "peso en gramos"),
                    Validador.validarSeleccion(cmbTueste.getValue(), "nivel de tueste"));
            case CatalogoCafe.TIPO_MOLIDO -> new CafeMolido(codigo, variedad, origen, intensidad, estado, cliente,
                    Validador.validarRango(txtBolsas.getText(), CafeMolido.BOLSAS_MIN, CafeMolido.BOLSAS_MAX, "cantidad de bolsas"),
                    Validador.validarSeleccion(cmbMolienda.getValue(), "tipo de molienda"));
            case CatalogoCafe.TIPO_CAPSULAS -> new Capsulas(codigo, variedad, origen, intensidad, estado, cliente,
                    Validador.validarRango(txtCajas.getText(), Capsulas.CAJAS_MIN, Capsulas.CAJAS_MAX, "cantidad de cajas"),
                    Validador.validarSeleccion(cmbCompatibilidad.getValue(), "compatibilidad"));
            default -> throw new IllegalArgumentException("Tipo de pedido no valido: " + tipo);
        };
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    public Pedido getPedidoGuardado() {
        return pedidoGuardado;
    }

    public boolean isGuardado() {
        return pedidoGuardado != null;
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }
}

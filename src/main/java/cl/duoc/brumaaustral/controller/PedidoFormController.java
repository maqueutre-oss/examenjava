package cl.duoc.brumaaustral.controller;

import cl.duoc.brumaaustral.exception.LimitePedidosException;
import cl.duoc.brumaaustral.exception.PersistenciaException;
import cl.duoc.brumaaustral.exception.ValidacionException;
import cl.duoc.brumaaustral.model.CafeGrano;
import cl.duoc.brumaaustral.model.CafeMolido;
import cl.duoc.brumaaustral.model.Capsulas;
import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.model.Compatibilidad;
import cl.duoc.brumaaustral.model.EstadoPedido;
import cl.duoc.brumaaustral.model.NivelTueste;
import cl.duoc.brumaaustral.model.Origen;
import cl.duoc.brumaaustral.model.Pedido;
import cl.duoc.brumaaustral.model.TipoMolienda;
import cl.duoc.brumaaustral.model.TipoPedido;
import cl.duoc.brumaaustral.repository.PedidoRepository;
import cl.duoc.brumaaustral.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador del formulario de pedido (vista secundaria).
 * Se usa tanto para registrar (RF1) como para editar (RF4).
 */
public class PedidoFormController {

    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblInfoCliente;

    // Datos comunes
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtVariedad;
    @FXML
    private ComboBox<Origen> cmbOrigen;
    @FXML
    private TextField txtIntensidad;
    @FXML
    private ComboBox<EstadoPedido> cmbEstado;
    @FXML
    private ComboBox<Cliente> cmbCliente;
    @FXML
    private ComboBox<TipoPedido> cmbTipo;

    // Datos propios de cada tipo
    @FXML
    private TitledPane panelGrano;
    @FXML
    private TextField txtPeso;
    @FXML
    private ComboBox<NivelTueste> cmbTueste;

    @FXML
    private TitledPane panelMolido;
    @FXML
    private TextField txtBolsas;
    @FXML
    private ComboBox<TipoMolienda> cmbMolienda;

    @FXML
    private TitledPane panelCapsulas;
    @FXML
    private TextField txtCajas;
    @FXML
    private ComboBox<Compatibilidad> cmbCompatibilidad;

    private PedidoRepository repositorio;
    private Pedido pedidoOriginal;
    private Pedido pedidoGuardado;

    /** Estado inicial de la vista: carga las listas cerradas y deshabilita los datos por tipo. */
    @FXML
    private void initialize() {
        cmbOrigen.getItems().setAll(Origen.values());
        cmbEstado.getItems().setAll(EstadoPedido.values());
        cmbTipo.getItems().setAll(TipoPedido.values());
        cmbTueste.getItems().setAll(NivelTueste.values());
        cmbMolienda.getItems().setAll(TipoMolienda.values());
        cmbCompatibilidad.getItems().setAll(Compatibilidad.values());

        // RF6: al elegir el tipo, solo quedan habilitados sus datos propios
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> habilitarCamposDeTipo(nuevo));
        cmbCliente.valueProperty().addListener((obs, anterior, nuevo) -> mostrarInfoCliente(nuevo));
        habilitarCamposDeTipo(null);
        mostrarInfoCliente(null);
    }

    /**
     * Recibe los datos desde la vista principal.
     * @param pedido null para registrar uno nuevo, o el pedido a editar.
     */
    public void configurar(PedidoRepository repositorio, Pedido pedido) {
        this.repositorio = repositorio;
        this.pedidoOriginal = pedido;
        cmbCliente.getItems().setAll(repositorio.listarClientes());

        if (pedido == null) {
            lblTitulo.setText("Registrar nuevo pedido");
            txtCodigo.setText(repositorio.sugerirCodigo());
            cmbEstado.setValue(EstadoPedido.RECIBIDO);
            cmbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar pedido " + pedido.getCodigo());
            cargarPedido(pedido);
        }
    }

    /** RF4: carga los datos del pedido a editar. El código no es editable. */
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

    private void habilitarCamposDeTipo(TipoPedido tipo) {
        panelGrano.setDisable(tipo != TipoPedido.GRANO);
        panelMolido.setDisable(tipo != TipoPedido.MOLIDO);
        panelCapsulas.setDisable(tipo != TipoPedido.CAPSULAS);
    }

    private void mostrarInfoCliente(Cliente cliente) {
        int limite = PedidoRepository.LIMITE_PEDIDOS_POR_CLIENTE;
        if (cliente == null) {
            lblInfoCliente.setText("Cada cliente puede tener como máximo " + limite + " pedidos.");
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
        } catch (LimitePedidosException e) {
            Alertas.advertencia("Límite de pedidos alcanzado", e.getMessage());
        } catch (ValidacionException e) {
            Alertas.advertencia("Revise los datos del pedido", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    /** Valida los campos del formulario y crea el subtipo de Pedido que corresponde. */
    private Pedido construirPedido() throws ValidacionException {
        String codigo = txtCodigo.getText();
        String variedad = txtVariedad.getText();
        Origen origen = Validador.validarSeleccion(cmbOrigen.getValue(), "origen");
        int intensidad = Validador.validarRango(txtIntensidad.getText(),
                Pedido.INTENSIDAD_MIN, Pedido.INTENSIDAD_MAX, "intensidad");
        Cliente cliente = Validador.validarSeleccion(cmbCliente.getValue(), "cliente");
        TipoPedido tipo = Validador.validarSeleccion(cmbTipo.getValue(), "tipo de pedido");
        EstadoPedido estado = (pedidoOriginal == null)
                ? EstadoPedido.RECIBIDO
                : Validador.validarSeleccion(cmbEstado.getValue(), "estado");

        return switch (tipo) {
            case GRANO -> new CafeGrano(codigo, variedad, origen, intensidad, estado, cliente,
                    Validador.validarRango(txtPeso.getText(), CafeGrano.PESO_MIN, CafeGrano.PESO_MAX, "peso en gramos"),
                    Validador.validarSeleccion(cmbTueste.getValue(), "nivel de tueste"));
            case MOLIDO -> new CafeMolido(codigo, variedad, origen, intensidad, estado, cliente,
                    Validador.validarRango(txtBolsas.getText(), CafeMolido.BOLSAS_MIN, CafeMolido.BOLSAS_MAX, "cantidad de bolsas"),
                    Validador.validarSeleccion(cmbMolienda.getValue(), "tipo de molienda"));
            case CAPSULAS -> new Capsulas(codigo, variedad, origen, intensidad, estado, cliente,
                    Validador.validarRango(txtCajas.getText(), Capsulas.CAJAS_MIN, Capsulas.CAJAS_MAX, "cantidad de cajas"),
                    Validador.validarSeleccion(cmbCompatibilidad.getValue(), "compatibilidad"));
        };
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    /** Pedido guardado en este formulario, o null si se canceló. */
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

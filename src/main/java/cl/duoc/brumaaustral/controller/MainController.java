package cl.duoc.brumaaustral.controller;

import cl.duoc.brumaaustral.exception.PersistenciaException;
import cl.duoc.brumaaustral.model.Pedido;
import cl.duoc.brumaaustral.repository.PedidoRepository;
import cl.duoc.brumaaustral.util.Formato;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;

/**
 * Controlador de la vista principal: tabla de pedidos, búsqueda en tiempo real
 * y acciones de registrar, editar y eliminar. Solo se comunica con el Repository.
 */
public class MainController {

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Pedido> tablaPedidos;
    @FXML
    private TableColumn<Pedido, String> colCodigo;
    @FXML
    private TableColumn<Pedido, String> colTipo;
    @FXML
    private TableColumn<Pedido, String> colVariedad;
    @FXML
    private TableColumn<Pedido, String> colDetalle;
    @FXML
    private TableColumn<Pedido, String> colCliente;
    @FXML
    private TableColumn<Pedido, String> colRut;
    @FXML
    private TableColumn<Pedido, String> colEstado;
    @FXML
    private TableColumn<Pedido, Number> colPrecio;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Label lblDetalle;
    @FXML
    private Label lblResumen;

    private PedidoRepository repositorio;
    private final ObservableList<Pedido> pedidos = FXCollections.observableArrayList();
    private FilteredList<Pedido> pedidosFiltrados;

    @FXML
    private void initialize() {
        configurarColumnas();

        pedidosFiltrados = new FilteredList<>(pedidos, pedido -> true);
        SortedList<Pedido> pedidosOrdenados = new SortedList<>(pedidosFiltrados);
        pedidosOrdenados.comparatorProperty().bind(tablaPedidos.comparatorProperty());
        tablaPedidos.setItems(pedidosOrdenados);

        // RF3: búsqueda en tiempo real, sin presionar ningún botón
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro(nuevo));

        tablaPedidos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionado) -> mostrarDetalle(seleccionado));
        tablaPedidos.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2 && tablaPedidos.getSelectionModel().getSelectedItem() != null) {
                onEditarPedido();
            }
        });
        mostrarDetalle(null);
    }

    /** Lo llama la clase de inicio para entregar el Repository y cargar los datos. */
    public void inicializar(PedidoRepository repositorio) {
        this.repositorio = repositorio;
        cargarDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().getNombre()));
        colVariedad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVariedad()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getRut()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getNombre()));
        // Polimorfismo: cada subtipo calcula su propio precio
        colPrecio.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().calcularPrecioTotal()));
        colPrecio.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : Formato.moneda(valor.intValue()));
            }
        });
    }

    private void cargarDatos() {
        try {
            repositorio.cargarDatos();
            refrescarTabla();
        } catch (PersistenciaException e) {
            Alertas.error("No se pudo conectar con la base de datos",
                    e.getMessage() + "\n\nRevise que MySQL esté iniciado, que exista la base bruma_austral "
                    + "y que el usuario y la clave de ConexionBD sean correctos.");
        }
    }

    private void refrescarTabla() {
        pedidos.setAll(repositorio.listarPedidos());
        actualizarResumen();
    }

    /** Filtra por código del pedido, nombre del cliente o RUT del cliente. */
    private void aplicarFiltro(String texto) {
        String criterio = (texto == null) ? "" : texto.trim().toLowerCase();
        pedidosFiltrados.setPredicate(pedido -> criterio.isEmpty()
                || pedido.getCodigo().toLowerCase().contains(criterio)
                || pedido.getCliente().getNombreCompleto().toLowerCase().contains(criterio)
                || pedido.getCliente().getRut().toLowerCase().contains(criterio));
        actualizarResumen();
    }

    private void actualizarResumen() {
        if (repositorio == null) {
            lblResumen.setText("");
            return;
        }
        lblResumen.setText(String.format("Pedidos registrados: %d   ·   Mostrando: %d   ·   Total: %s   ·   Máximo por cliente: %d",
                repositorio.getCantidadPedidos(), pedidosFiltrados.size(),
                Formato.moneda(repositorio.calcularTotalPedidos()), PedidoRepository.LIMITE_PEDIDOS_POR_CLIENTE));
    }

    /** Muestra la etiqueta de empaque y el tiempo de preparación (interfaz Etiquetable). */
    private void mostrarDetalle(Pedido pedido) {
        boolean haySeleccion = pedido != null;
        btnEditar.setDisable(!haySeleccion);
        btnEliminar.setDisable(!haySeleccion);
        if (haySeleccion) {
            lblDetalle.setText("Etiqueta: " + pedido.generarEtiqueta()
                    + "\nPreparación estimada: " + pedido.calcularMinutosPreparacion() + " minutos");
        } else {
            lblDetalle.setText("Seleccione un pedido para ver su etiqueta de empaque y el tiempo de preparación.");
        }
    }

    @FXML
    private void onNuevoPedido() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.advertencia("Ningún pedido seleccionado", "Seleccione en la tabla el pedido que desea editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    /** RF5: elimina el pedido seleccionado previa confirmación. */
    @FXML
    private void onEliminarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.advertencia("Ningún pedido seleccionado", "Seleccione en la tabla el pedido que desea eliminar.");
            return;
        }
        boolean confirmado = Alertas.confirmar("¿Eliminar el pedido " + seleccionado.getCodigo() + "?",
                seleccionado.getTipo() + " de " + seleccionado.getCliente().getNombreCompleto()
                + ". Esta acción no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            repositorio.eliminarPedido(seleccionado);
            refrescarTabla();
            Alertas.informacion("Pedido eliminado", "El pedido " + seleccionado.getCodigo() + " fue eliminado.");
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    /** Abre el formulario (vista secundaria) para registrar o editar, y actualiza la tabla al volver. */
    private void abrirFormulario(Pedido pedido) {
        String titulo = (pedido == null) ? "Nuevo pedido" : "Editar pedido " + pedido.getCodigo();
        try {
            PedidoFormController formulario = Navegador.abrirModal("pedido-form.fxml", titulo,
                    tablaPedidos.getScene().getWindow(),
                    (PedidoFormController controlador) -> controlador.configurar(repositorio, pedido));

            if (formulario.isGuardado()) {
                refrescarTabla();
                tablaPedidos.getSelectionModel().select(formulario.getPedidoGuardado());
                tablaPedidos.scrollTo(formulario.getPedidoGuardado());
            }
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el formulario", e.getMessage());
        }
    }
}

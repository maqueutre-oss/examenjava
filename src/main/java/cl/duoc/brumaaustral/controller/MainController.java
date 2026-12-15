package cl.duoc.brumaaustral.controller;

import cl.duoc.brumaaustral.model.CatalogoCafe;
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
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.List;

public class MainController {

    private static final List<String> CLASES_ESTADO =
            List.of("estado-recibido", "estado-en-preparacion", "estado-listo", "estado-entregado");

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
        configurarEstiloPorEstado();

        pedidosFiltrados = new FilteredList<>(pedidos, pedido -> true);
        SortedList<Pedido> pedidosOrdenados = new SortedList<>(pedidosFiltrados);
        pedidosOrdenados.comparatorProperty().bind(tablaPedidos.comparatorProperty());
        tablaPedidos.setItems(pedidosOrdenados);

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

    public void inicializar(PedidoRepository repositorio) {
        this.repositorio = repositorio;
        cargarDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colVariedad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVariedad()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getRut()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().calcularPrecioTotal()));
        colPrecio.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : Formato.moneda(valor.intValue()));
            }
        });
    }

    private void configurarEstiloPorEstado() {
        tablaPedidos.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(Pedido pedido, boolean vacia) {
                super.updateItem(pedido, vacia);
                getStyleClass().removeAll(CLASES_ESTADO);
                if (!vacia && pedido != null) {
                    getStyleClass().add(claseCssDeEstado(pedido.getEstado()));
                }
            }
        });
    }

    private static String claseCssDeEstado(String estado) {
        if (estado == null) {
            return "estado-recibido";
        }
        return switch (estado.trim().toLowerCase()) {
            case "en preparacion", "en preparación" -> "estado-en-preparacion";
            case "listo" -> "estado-listo";
            case "entregado" -> "estado-entregado";
            default -> "estado-recibido";
        };
    }

    private void cargarDatos() {
        try {
            repositorio.cargarDatos();
            refrescarTabla();
        } catch (IllegalStateException e) {
            Alertas.error("No se pudo conectar con la base de datos",
                    e.getMessage() + "\n\nRevise que MySQL este iniciado, que exista la base bruma_austral "
                    + "y que el usuario y la clave de ConexionBD sean correctos.");
        }
    }

    private void refrescarTabla() {
        pedidos.setAll(repositorio.listarPedidos());
        actualizarResumen();
    }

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
        lblResumen.setText(String.format("Pedidos registrados: %d   ·   Mostrando: %d   ·   Total: %s   ·   Maximo por cliente: %d",
                repositorio.getCantidadPedidos(), pedidosFiltrados.size(),
                Formato.moneda(repositorio.calcularTotalPedidos()), PedidoRepository.LIMITE_PEDIDOS_POR_CLIENTE));
    }

    private void mostrarDetalle(Pedido pedido) {
        boolean haySeleccion = pedido != null;
        btnEditar.setDisable(!haySeleccion);
        btnEliminar.setDisable(!haySeleccion);
        if (haySeleccion) {
            lblDetalle.setText("Etiqueta: " + pedido.generarEtiqueta()
                    + "\nPreparacion estimada: " + pedido.calcularMinutosPreparacion() + " minutos");
        } else {
            lblDetalle.setText("Seleccione un pedido para ver su etiqueta de empaque y el tiempo de preparacion.");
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
            Alertas.advertencia("Ningun pedido seleccionado", "Seleccione en la tabla el pedido que desea editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.advertencia("Ningun pedido seleccionado", "Seleccione en la tabla el pedido que desea eliminar.");
            return;
        }
        boolean confirmado = Alertas.confirmar("¿Eliminar el pedido " + seleccionado.getCodigo() + "?",
                seleccionado.getTipo() + " de " + seleccionado.getCliente().getNombreCompleto()
                + ". Esta accion no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            repositorio.eliminarPedido(seleccionado);
            refrescarTabla();
            Alertas.informacion("Pedido eliminado", "El pedido " + seleccionado.getCodigo() + " fue eliminado.");
        } catch (IllegalStateException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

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

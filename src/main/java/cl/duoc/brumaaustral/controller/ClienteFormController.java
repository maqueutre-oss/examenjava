package cl.duoc.brumaaustral.controller;

import cl.duoc.brumaaustral.exception.PersistenciaException;
import cl.duoc.brumaaustral.exception.ValidacionException;
import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.repository.PedidoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador del formulario para registrar un cliente nuevo
 * en el mismo momento en que se registra un pedido (RF1).
 */
public class ClienteFormController {

    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtCorreo;

    private PedidoRepository repositorio;
    private Cliente clienteRegistrado;

    /** Datos que entrega el controlador que abre esta vista. */
    public void configurar(PedidoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText(), txtCorreo.getText());
            repositorio.registrarCliente(cliente);
            clienteRegistrado = cliente;
            cerrar();
        } catch (ValidacionException e) {
            Alertas.advertencia("Revise los datos del cliente", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    /** Cliente creado en este formulario, o null si se canceló. */
    public Cliente getClienteRegistrado() {
        return clienteRegistrado;
    }

    private void cerrar() {
        ((Stage) txtRut.getScene().getWindow()).close();
    }
}

package cl.duoc.brumaaustral.controller;

import cl.duoc.brumaaustral.model.Cliente;
import cl.duoc.brumaaustral.repository.PedidoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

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
        } catch (IllegalArgumentException e) {
            Alertas.advertencia("Revise los datos del cliente", e.getMessage());
        } catch (IllegalStateException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    public Cliente getClienteRegistrado() {
        return clienteRegistrado;
    }

    private void cerrar() {
        ((Stage) txtRut.getScene().getWindow()).close();
    }
}

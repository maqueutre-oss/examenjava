package cl.duoc.brumaaustral.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.net.URL;
import java.util.Optional;

/**
 * Cuadros de diálogo reutilizados por todos los controladores.
 * Aplican la misma hoja de estilos de la aplicación.
 */
public final class Alertas {

    private static final String HOJA_ESTILOS = "/cl/duoc/brumaaustral/css/estilos.css";

    private Alertas() {
        // Clase utilitaria: no se instancia
    }

    public static void informacion(String titulo, String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, titulo, mensaje);
    }

    public static void advertencia(String titulo, String mensaje) {
        mostrar(Alert.AlertType.WARNING, titulo, mensaje);
    }

    public static void error(String titulo, String mensaje) {
        mostrar(Alert.AlertType.ERROR, titulo, mensaje);
    }

    /** Pide confirmación al usuario. Devuelve true solo si presiona Aceptar. */
    public static boolean confirmar(String titulo, String mensaje) {
        Alert alerta = crear(Alert.AlertType.CONFIRMATION, titulo, mensaje);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        crear(tipo, titulo, mensaje).showAndWait();
    }

    private static Alert crear(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle("Bruma Austral");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        URL hoja = Alertas.class.getResource(HOJA_ESTILOS);
        if (hoja != null) {
            alerta.getDialogPane().getStylesheets().add(hoja.toExternalForm());
        }
        return alerta;
    }
}

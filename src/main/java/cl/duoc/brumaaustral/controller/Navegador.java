package cl.duoc.brumaaustral.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * Abre vistas secundarias como ventanas modales.
 * Antes de mostrar la ventana entrega los datos al controlador de la vista
 * (por medio del "configurador") y, al cerrarse, devuelve ese controlador
 * para que la vista que la abrió lea el resultado.
 */
public final class Navegador {

    private static final String CARPETA_VISTAS = "/cl/duoc/brumaaustral/view/";

    private Navegador() {
        // Clase utilitaria: no se instancia
    }

    public static <T> T abrirModal(String archivoFxml, String titulo, Window propietario, Consumer<T> configurador)
            throws IOException {
        FXMLLoader loader = new FXMLLoader(Navegador.class.getResource(CARPETA_VISTAS + archivoFxml));
        Parent raiz = loader.load();
        T controlador = loader.getController();
        configurador.accept(controlador);

        Stage ventana = new Stage();
        ventana.initOwner(propietario);
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle(titulo);
        ventana.setResizable(false);
        ventana.setScene(new Scene(raiz));
        ventana.showAndWait();

        return controlador;
    }
}

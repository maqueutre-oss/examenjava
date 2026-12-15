package cl.duoc.brumaaustral;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase de inicio de la aplicación JavaFX.
 * Por ahora solo carga la vista principal.
 */
public class BrumaAustralApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(BrumaAustralApp.class.getResource("view/main-view.fxml"));
        Scene escena = new Scene(loader.load(), 1150, 680);

        stage.setTitle("Bruma Austral - Gestión de pedidos");
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

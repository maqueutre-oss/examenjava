package cl.duoc.brumaaustral;

import cl.duoc.brumaaustral.controller.MainController;
import cl.duoc.brumaaustral.dao.ClienteDAOMySQL;
import cl.duoc.brumaaustral.dao.PedidoDAOMySQL;
import cl.duoc.brumaaustral.repository.PedidoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase de inicio de la aplicacion JavaFX.
 * Carga la vista principal y entrega al controlador el Repository,
 * que a su vez recibe las implementaciones concretas de los DAO.
 */
public class BrumaAustralApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(BrumaAustralApp.class.getResource("view/main-view.fxml"));
        Scene escena = new Scene(loader.load(), 1150, 680);

        MainController controlador = loader.getController();
        PedidoRepository repositorio = new PedidoRepository(new PedidoDAOMySQL(), new ClienteDAOMySQL());

        stage.setTitle("Bruma Austral - Gestión de pedidos");
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setScene(escena);
        stage.show();

        controlador.inicializar(repositorio);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

package cl.duoc.rescategamer;

import cl.duoc.rescategamer.controller.MainController;
import cl.duoc.rescategamer.dao.ClienteDAOImpl;
import cl.duoc.rescategamer.dao.PedidoDAOImpl;
import cl.duoc.rescategamer.repository.RescateGamerRepository;
import cl.duoc.rescategamer.view.Vistas;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        
        RescateGamerRepository repositorio = new RescateGamerRepository(new PedidoDAOImpl(), new ClienteDAOImpl());

        FXMLLoader cargador = new FXMLLoader(App.class.getResource(Vistas.PRINCIPAL));
        cargador.setControllerFactory(clase -> new MainController(repositorio));

        Scene escena = new Scene(cargador.load());
        escena.getStylesheets().add(Vistas.hojaDeEstilos());

        stage.setTitle("Rescate Gamer");
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

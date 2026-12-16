package cl.duoc.rescategamer;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Rescate Gamer");
        stage.setScene(new Scene(new Label("Rescate Gamer"), 400, 300));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

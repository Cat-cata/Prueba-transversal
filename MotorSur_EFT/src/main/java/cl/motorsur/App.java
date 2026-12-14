package cl.motorsur;

import cl.motorsur.controller.MainController;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        new MainController(stage).mostrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

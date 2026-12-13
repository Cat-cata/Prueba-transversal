package main.java;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/veterinaria/mascotas.fxml"));
        Scene scene = new Scene(loader.load(), 760, 520);
        stage.setTitle("Sistema de Veterinaria");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) { launch(args); }
}
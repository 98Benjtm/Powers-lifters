package com.example.power;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class powerApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(powerApp.class.getResource("/com/example/power/PrincipalView.fxml"));
        Scene scene = new Scene(loader.load(), 1150, 650);
        scene.getStylesheets().add(powerApp.class.getResource("/com/example/power/estilos.css").toExternalForm());

        stage.setTitle("Power Lifters - Gestión de Servicios");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
package com.example.power;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class powerApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlUrl = powerApp.class.getResource("/com/example/power/power-view.fxml");
        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró power-view.fxml en /com/example/power/");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        Scene scene = new Scene(root, 1040, 660);
        stage.setTitle("Power Lifters — Gestión de Servicios");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
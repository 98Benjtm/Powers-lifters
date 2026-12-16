package com.example.power;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class PowerController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}

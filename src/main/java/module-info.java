module com.example.power {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.power to javafx.fxml;
    opens com.example.power.model to javafx.base;

    exports com.example.power;
    exports com.example.power.model;
    exports com.example.power.dao;
    exports com.example.power.repository;
}
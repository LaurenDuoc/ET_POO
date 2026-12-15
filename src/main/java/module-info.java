module org.example.et_poo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example.et_poo to javafx.fxml;
    opens controller to javafx.fxml;
    opens model to javafx.base;

    exports org.example.et_poo;
    exports model;
    exports config;
    exports dao;
    exports repository;
    exports controller;
}
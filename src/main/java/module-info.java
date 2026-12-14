module org.example.et_poo {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.et_poo to javafx.fxml;
    exports org.example.et_poo;
}
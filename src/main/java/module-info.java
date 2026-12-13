module com.example.mindeye {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.mindeye to javafx.fxml;
    exports com.example.mindeye;
    exports com.example.mindeye.model;
}

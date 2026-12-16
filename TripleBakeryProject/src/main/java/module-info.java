module com.example.triplebakeryproject {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.example.triplebakeryproject.Modelo to javafx.base;

    opens com.example.triplebakeryproject to javafx.fxml;
    exports com.example.triplebakeryproject;

    opens com.example.triplebakeryproject.Controller to javafx.fxml;
    exports com.example.triplebakeryproject.Controller;
}
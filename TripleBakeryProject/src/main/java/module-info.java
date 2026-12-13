module com.example.triplebakeryproject {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires org.kordamp.bootstrapfx.core;

    opens com.example.triplebakeryproject to javafx.fxml;
    exports com.example.triplebakeryproject;
}
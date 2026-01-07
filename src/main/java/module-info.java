module com.example.lab12 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires java.xml;


    opens com.example.lab12 to javafx.fxml;
    exports com.example.lab12;
}
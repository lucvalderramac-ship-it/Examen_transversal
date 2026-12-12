module com.example.smartfiteft {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.cl.duoc.smartfit to javafx.fxml;
    exports com.example.cl.duoc.smartfit;
}
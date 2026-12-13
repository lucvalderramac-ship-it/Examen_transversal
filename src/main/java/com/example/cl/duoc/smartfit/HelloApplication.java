package com.example.cl.duoc.smartfit;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("principal-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 860, 520);
        if (HelloApplication.class.getResource("estilos.css") != null) {
            scene.getStylesheets().add(HelloApplication.class.getResource("estilos.css").toExternalForm());
        }
        stage.setTitle("SmartFit Puerto El Llano - Gestion de Membresias");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/view/main-view.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("CintaViva");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
package com.example.theatre;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class TheatreApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        UserManager.initialize();

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/theatre/Login.fxml")
        );

        stage.setTitle("Театр — вход в систему");
        stage.setScene(new Scene(loader.load(), 430, 300));
        stage.setMinWidth(430);
        stage.setMinHeight(300);
        stage.show();
    }
}

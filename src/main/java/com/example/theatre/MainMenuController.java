package com.example.theatre;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class MainMenuController {

    @FXML private TabPane tabPane;
    @FXML private Label userLabel;

    @FXML
    public void initialize() {
        User user = Session.getUser();

        userLabel.setText(
                "Пользователь: " + user.getLogin()
                        + " | роль: " + user.getRole()
        );

        boolean admin = user.getRole().equals("admin");
        boolean cashier = user.getRole().equals("cashier");

        for (Tab tab : tabPane.getTabs()) {
            String tabName = tab.getText();

            if (tabName.equals("Актёры")
                    || tabName.equals("Цены")
                    || tabName.equals("Пользователи")
                    || tabName.equals("Аналитика")) {
                tab.setDisable(!admin);
            }

            if (tabName.equals("Отзывы") && cashier) {
                tab.setDisable(true);
            }
        }
    }

    @FXML
    private void handleLogout() {
        Session.clear();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Stage stage = (Stage) tabPane.getScene().getWindow();

            stage.setTitle("Театр — вход в систему");
            stage.setScene(new Scene(loader.load(), 430, 300));

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(
                Alert.AlertType.INFORMATION,
                "Учебная система учёта театральных мероприятий. JavaFX + TXT."
        );

        alert.setTitle("О программе");
        alert.showAndWait();
    }
}

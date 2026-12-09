package com.example.theatre;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin() {
        try {
            String login = loginField.getText().trim();
            String password = passwordField.getText();

            User user = UserManager.authenticate(login, password);

            if (user == null) {
                showError("Ошибка входа", "Неверный логин или пароль.");
                return;
            }

            Session.setUser(user);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("MainMenu.fxml"));
            Stage stage = (Stage) loginField.getScene().getWindow();

            stage.setTitle("Театр — " + user.getLogin());
            stage.setScene(new Scene(loader.load(), 1050, 700));
            stage.setMinWidth(900);
            stage.setMinHeight(600);

        } catch (Exception e) {
            showError("Вход не выполнен", e.getMessage());
        }
    }

    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Register.fxml"));
            Stage stage = new Stage();

            stage.setTitle("Регистрация зрителя");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(loader.load(), 400, 260));
            stage.showAndWait();

        } catch (Exception e) {
            showError("Ошибка", e.getMessage());
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

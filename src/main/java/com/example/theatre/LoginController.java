package com.example.theatre;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    @FXML
    public void initialize() {
        UserManager.loadUsers();
    }

    @FXML
    private void handleLogin() {
        UserAccount user = UserManager.authenticate(loginField.getText().trim(), passwordField.getText());
        if (user == null) {
            messageLabel.setText("Неверный логин или пароль.");
            return;
        }
        openMainWindow(user);
    }

    @FXML
    private void handleRegister() {
        if (UserManager.register(loginField.getText().trim(), passwordField.getText())) {
            messageLabel.setText("Аккаунт создан. Теперь войдите.");
            passwordField.clear();
        } else {
            messageLabel.setText("Логин занят или пароль короче 4 символов.");
        }
    }

    private void openMainWindow(UserAccount user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/theatre/MainMenu.fxml"));
            Scene scene = new Scene(loader.load(), 1000, 650);
            MainMenuController controller = loader.getController();
            controller.setCurrentUser(user);
            Stage stage = (Stage) loginField.getScene().getWindow();
            stage.setTitle("Театр — главное меню");
            stage.setScene(scene);
            stage.setResizable(true);
            stage.centerOnScreen();
        } catch (Exception e) {
            messageLabel.setText("Не удалось открыть главное окно: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
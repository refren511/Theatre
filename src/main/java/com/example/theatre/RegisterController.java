package com.example.theatre;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;

    @FXML
    private void handleSave() {
        try {
            String password = passwordField.getText();

            if (!password.equals(confirmField.getText())) {
                throw new IllegalArgumentException("Пароли не совпадают.");
            }

            UserManager.register(loginField.getText().trim(), password);

            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Учётная запись создана."
            ).showAndWait();

            close();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void handleCancel() {
        close();
    }

    private void close() {
        Stage stage = (Stage) loginField.getScene().getWindow();
        stage.close();
    }
}

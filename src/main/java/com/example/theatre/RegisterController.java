package com.example.theatre;
import javafx.fxml.FXML;import javafx.scene.control.*;import javafx.stage.Stage;
public class RegisterController {
    @FXML private TextField loginField;@FXML private PasswordField passwordField;@FXML private PasswordField confirmField;
    @FXML private void handleSave(){try{if(!passwordField.getText().equals(confirmField.getText()))throw new IllegalArgumentException("Пароли не совпадают.");UserManager.register(loginField.getText().trim(),passwordField.getText());new Alert(Alert.AlertType.INFORMATION,"Учётная запись создана.").showAndWait();close();}catch(Exception e){new Alert(Alert.AlertType.ERROR,e.getMessage()).showAndWait();}}
    @FXML private void handleCancel(){close();}private void close(){((Stage)loginField.getScene().getWindow()).close();}
}
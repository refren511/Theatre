package com.example.theatre;
import javafx.fxml.FXML;import javafx.fxml.FXMLLoader;import javafx.scene.Scene;import javafx.scene.control.*;import javafx.stage.*;
public class LoginController {
    @FXML private TextField loginField;@FXML private PasswordField passwordField;
    @FXML private void handleLogin(){try{User u=UserManager.authenticate(loginField.getText().trim(),passwordField.getText());if(u==null){alert("Ошибка входа","Неверный логин или пароль.");return;}Session.setUser(u);FXMLLoader l=new FXMLLoader(getClass().getResource("MainMenu.fxml"));Stage s=(Stage)loginField.getScene().getWindow();s.setTitle("Театр — "+u.getLogin());s.setScene(new Scene(l.load(),1050,700));s.setMinWidth(900);s.setMinHeight(600);}catch(Exception e){alert("Вход не выполнен",e.getMessage());}}
    @FXML private void handleRegister(){try{FXMLLoader l=new FXMLLoader(getClass().getResource("Register.fxml"));Stage s=new Stage();s.setTitle("Регистрация зрителя");s.initModality(Modality.APPLICATION_MODAL);s.setScene(new Scene(l.load(),400,260));s.showAndWait();}catch(Exception e){alert("Ошибка",e.getMessage());}}
    private void alert(String h,String m){Alert a=new Alert(Alert.AlertType.ERROR);a.setHeaderText(h);a.setContentText(m);a.showAndWait();}
}
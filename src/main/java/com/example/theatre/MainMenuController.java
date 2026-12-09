package com.example.theatre;
import javafx.fxml.FXML;import javafx.fxml.FXMLLoader;import javafx.scene.control.*;import javafx.stage.Stage;
public class MainMenuController {
    @FXML private TabPane tabPane;@FXML private Label userLabel;
    @FXML public void initialize(){User u=Session.getUser();userLabel.setText("Пользователь: "+u.getLogin()+" | роль: "+u.getRole());for(Tab t:tabPane.getTabs()){String n=t.getText();boolean admin=u.getRole().equals("admin"),cashier=u.getRole().equals("cashier");if(n.equals("Актёры")||n.equals("Цены")||n.equals("Пользователи")||n.equals("Аналитика"))t.setDisable(!admin);if(n.equals("Отзывы")&&u.getRole().equals("cashier"))t.setDisable(true);if(n.equals("Билеты")&&!(admin||cashier||u.getRole().equals("viewer")))t.setDisable(true);}}
    @FXML private void handleLogout(){Session.clear();try{FXMLLoader l=new FXMLLoader(getClass().getResource("Login.fxml"));Stage s=(Stage)tabPane.getScene().getWindow();s.setTitle("Театр — вход в систему");s.setScene(new javafx.scene.Scene(l.load(),430,300));}catch(Exception e){new Alert(Alert.AlertType.ERROR,e.getMessage()).showAndWait();}}
    @FXML private void handleAbout(){new Alert(Alert.AlertType.INFORMATION,"Учебная система учёта театральных мероприятий. JavaFX + TXT.").showAndWait();}
}
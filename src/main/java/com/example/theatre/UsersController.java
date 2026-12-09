package com.example.theatre;
import javafx.collections.FXCollections;import javafx.fxml.FXML;import javafx.scene.control.*;import javafx.scene.control.cell.PropertyValueFactory;
public class UsersController {
    @FXML private TableView<User> usersTable;@FXML private TableColumn<User,String> loginCol,roleCol;@FXML private TableColumn<User,Boolean> blockedCol;
    @FXML public void initialize(){loginCol.setCellValueFactory(new PropertyValueFactory<>("login"));roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));blockedCol.setCellValueFactory(new PropertyValueFactory<>("blocked"));refresh();}
    @FXML private void handleToggle(){User u=usersTable.getSelectionModel().getSelectedItem();if(u==null){new Alert(Alert.AlertType.WARNING,"Выберите пользователя.").showAndWait();return;}if(u.getRole().equals("admin")){new Alert(Alert.AlertType.WARNING,"Нельзя блокировать администратора.").showAndWait();return;}UserManager.setBlocked(u.getLogin(),!u.isBlocked());refresh();}
    private void refresh(){usersTable.setItems(FXCollections.observableArrayList(UserManager.getAll()));}
}
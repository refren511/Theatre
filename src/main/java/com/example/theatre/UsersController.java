package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class UsersController {

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, String> loginCol;
    @FXML private TableColumn<User, String> roleCol;
    @FXML private TableColumn<User, Boolean> blockedCol;

    @FXML
    public void initialize() {
        loginCol.setCellValueFactory(new PropertyValueFactory<>("login"));
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        blockedCol.setCellValueFactory(new PropertyValueFactory<>("blocked"));

        refresh();
    }

    @FXML
    private void handleToggle() {
        User user = usersTable.getSelectionModel().getSelectedItem();

        if (user == null) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Выберите пользователя."
            ).showAndWait();
            return;
        }

        if (user.getRole().equals("admin")) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Нельзя блокировать администратора."
            ).showAndWait();
            return;
        }

        UserManager.setBlocked(user.getLogin(), !user.isBlocked());
        refresh();
    }

    private void refresh() {
        usersTable.setItems(
                FXCollections.observableArrayList(UserManager.getAll())
        );
    }
}

package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.util.ArrayList;
import java.util.List;

public class ActorsController {

    @FXML private TableView<Actor> actorsTable;
    @FXML private TableColumn<Actor, Integer> idCol;
    @FXML private TableColumn<Actor, Integer> experienceCol;
    @FXML private TableColumn<Actor, String> nameCol;
    @FXML private TableColumn<Actor, String> rolesCol;
    @FXML private ComboBox<TheatreEvent> eventCombo;
    @FXML private TextField roleField;
    @FXML private TextField searchField;
    @FXML private ListView<String> assignmentsList;

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        experienceCol.setCellValueFactory(new PropertyValueFactory<>("experience"));
        rolesCol.setCellValueFactory(new PropertyValueFactory<>("mainRoles"));

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> filterActors()
        );

        List<TheatreEvent> plays = new ArrayList<>();

        for (TheatreEvent event : EventManager.getAll()) {
            if (event.getType().equals("Спектакль")) {
                plays.add(event);
            }
        }

        eventCombo.setItems(FXCollections.observableArrayList(plays));
        eventCombo.valueProperty().addListener(
                (observable, oldValue, newValue) -> loadAssignments()
        );

        refresh();
    }

    @FXML
    private void handleAdd() {
        editActor(null);
    }

    @FXML
    private void handleEdit() {
        Actor actor = actorsTable.getSelectionModel().getSelectedItem();

        if (actor == null) {
            showWarning("Выберите актёра.");
            return;
        }

        editActor(actor);
    }

    private void editActor(Actor oldActor) {
        Dialog<ButtonType> dialog = new Dialog<>();

        if (oldActor == null) {
            dialog.setTitle("Новый актёр");
        } else {
            dialog.setTitle("Изменение актёра");
        }

        ButtonType saveButton = new ButtonType(
                "Сохранить",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField nameField = new TextField();
        TextField experienceField = new TextField();
        TextField rolesField = new TextField();

        if (oldActor != null) {
            nameField.setText(oldActor.getFullName());
            experienceField.setText(String.valueOf(oldActor.getExperience()));
            rolesField.setText(oldActor.getMainRoles());
        }

        GridPane form = new GridPane();
        form.setVgap(8);
        form.setHgap(10);

        form.addRow(0, new Label("ФИО"), nameField);
        form.addRow(1, new Label("Стаж (лет)"), experienceField);
        form.addRow(2, new Label("Основные роли"), rolesField);

        dialog.getDialogPane().setContent(form);

        dialog.showAndWait().ifPresent(button -> {
            if (button != saveButton) {
                return;
            }

            try {
                String name = nameField.getText().trim();
                int experience = Integer.parseInt(experienceField.getText());

                if (name.isBlank() || experience < 0) {
                    throw new IllegalArgumentException("Проверьте ФИО и стаж.");
                }

                if (oldActor == null) {
                    Actor actor = new Actor(
                            ActorManager.nextId(),
                            name,
                            experience,
                            rolesField.getText()
                    );

                    ActorManager.add(actor);
                } else {
                    oldActor.update(name, experience, rolesField.getText());
                    ActorManager.update(oldActor);
                }

                refresh();

            } catch (Exception e) {
                showWarning(e.getMessage());
            }
        });
    }

    @FXML
    private void handleDelete() {
        Actor actor = actorsTable.getSelectionModel().getSelectedItem();

        if (actor == null) {
            showWarning("Выберите актёра.");
            return;
        }

        if (RoleAssignmentManager.actorAssigned(actor.getId())) {
            showWarning("Сначала снимите актёра со всех ролей.");
            return;
        }

        ActorManager.delete(actor.getId());
        refresh();
    }

    @FXML
    private void handleAssign() {
        Actor actor = actorsTable.getSelectionModel().getSelectedItem();
        TheatreEvent event = eventCombo.getValue();

        try {
            if (actor == null || event == null) {
                throw new IllegalArgumentException("Выберите актёра и спектакль.");
            }

            RoleAssignmentManager.assign(
                    event.getId(),
                    actor.getId(),
                    roleField.getText()
            );

            roleField.clear();
            loadAssignments();

        } catch (Exception e) {
            showWarning(e.getMessage());
        }
    }

    @FXML
    private void handleRemoveAssignment() {
        TheatreEvent event = eventCombo.getValue();
        String selected = assignmentsList.getSelectionModel().getSelectedItem();

        if (event == null || selected == null) {
            showWarning("Выберите назначение в списке.");
            return;
        }

        for (RoleAssignment assignment : RoleAssignmentManager.forEvent(event.getId())) {
            Actor actor = ActorManager.find(assignment.getActorId());

            String actorName = actor == null ? "актёр удалён" : actor.getFullName();
            String assignmentName = assignment.getRoleName() + " — " + actorName;

            if (assignmentName.equals(selected)) {
                RoleAssignmentManager.remove(
                        event.getId(),
                        assignment.getActorId(),
                        assignment.getRoleName()
                );
                break;
            }
        }

        loadAssignments();
    }

    private void loadAssignments() {
        assignmentsList.getItems().clear();

        TheatreEvent event = eventCombo.getValue();
        if (event == null) {
            return;
        }

        for (RoleAssignment assignment : RoleAssignmentManager.forEvent(event.getId())) {
            Actor actor = ActorManager.find(assignment.getActorId());

            String actorName = actor == null ? "актёр удалён" : actor.getFullName();
            assignmentsList.getItems().add(
                    assignment.getRoleName() + " — " + actorName
            );
        }
    }

    private void refresh() {
        filterActors();
    }

    private void filterActors() {
        String search = "";

        if (searchField != null && searchField.getText() != null) {
            search = searchField.getText().toLowerCase();
        }

        List<Actor> result = new ArrayList<>();

        for (Actor actor : ActorManager.getAll()) {
            boolean matchesName = actor.getFullName().toLowerCase().contains(search);
            boolean matchesRole = actor.getMainRoles().toLowerCase().contains(search);
            boolean matchesExperience = String.valueOf(actor.getExperience()).contains(search);

            if (matchesName || matchesRole || matchesExperience) {
                result.add(actor);
            }
        }

        actorsTable.setItems(FXCollections.observableArrayList(result));
    }

    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }
}

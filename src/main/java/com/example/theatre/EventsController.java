package com.example.theatre;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventsController {

    @FXML private TableView<TheatreEvent> eventsTable;
    @FXML private TableColumn<TheatreEvent, Integer> idCol;
    @FXML private TableColumn<TheatreEvent, String> titleCol;
    @FXML private TableColumn<TheatreEvent, String> typeCol;
    @FXML private TableColumn<TheatreEvent, String> hallCol;
    @FXML private TableColumn<TheatreEvent, String> dateCol;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> typeFilter;
    @FXML private Label detailsLabel;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private List<TheatreEvent> allEvents = new ArrayList<>();

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dateText"));

        hallCol.setCellValueFactory(cell -> {
            Hall hall = HallManager.find(cell.getValue().getHallId());
            String hallName = hall == null ? "—" : hall.getName();

            return new SimpleStringProperty(hallName);
        });

        typeFilter.setItems(
                FXCollections.observableArrayList("Все", "Спектакль", "Концерт")
        );
        typeFilter.setValue("Все");

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> filterEvents()
        );

        typeFilter.valueProperty().addListener(
                (observable, oldValue, newValue) -> filterEvents()
        );

        eventsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldEvent, newEvent) -> showDetails(newEvent)
        );

        boolean admin = Session.getUser().getRole().equals("admin");

        addButton.setVisible(admin);
        editButton.setVisible(admin);
        deleteButton.setVisible(admin);

        loadEvents();
    }

    private void loadEvents() {
        allEvents = EventManager.getAll();
        filterEvents();
    }

    private void filterEvents() {
        String search = searchField.getText() == null
                ? ""
                : searchField.getText().toLowerCase();

        String selectedType = typeFilter.getValue();
        List<TheatreEvent> result = new ArrayList<>();

        for (TheatreEvent event : allEvents) {
            Hall hall = HallManager.find(event.getHallId());
            String hallName = hall == null ? event.getHallId() : hall.getName();

            boolean matchesType = selectedType == null
                    || selectedType.equals("Все")
                    || event.getType().equals(selectedType);

            boolean matchesSearch = event.getTitle().toLowerCase().contains(search)
                    || event.getDateText().toLowerCase().contains(search)
                    || hallName.toLowerCase().contains(search);

            if (matchesType && matchesSearch) {
                result.add(event);
            }
        }

        eventsTable.setItems(FXCollections.observableArrayList(result));
    }

    private void showDetails(TheatreEvent event) {
        if (event == null) {
            detailsLabel.setText("Выберите мероприятие.");
            return;
        }

        Hall hall = HallManager.find(event.getHallId());
        String hallName = hall == null ? event.getHallId() : hall.getName();

        StringBuilder details = new StringBuilder();
        details.append(event.getTitle());
        details.append("\nТип: ").append(event.getType());
        details.append("\nДата: ").append(event.getDateText());
        details.append("\nЗал: ").append(hallName);
        details.append("\nОписание: ").append(event.getDescription());

        if (event.getType().equals("Спектакль")) {
            details.append("\nРежиссёр: ").append(event.getDirector());
            details.append("\nПремьера: ").append(event.getPremiereDate());
            details.append("\nСостав: ");

            List<RoleAssignment> cast = RoleAssignmentManager.forEvent(event.getId());

            if (cast.isEmpty()) {
                details.append("распределение ролей ещё не выполнено");
            } else {
                for (RoleAssignment assignment : cast) {
                    Actor actor = ActorManager.find(assignment.getActorId());

                    if (actor != null) {
                        details.append("\n")
                                .append(assignment.getRoleName())
                                .append(" — ")
                                .append(actor.getFullName());
                    }
                }
            }

            double averageRating = ReviewManager.average(event.getId());

            if (averageRating == 0) {
                details.append("\nОтзывов пока нет");
            } else {
                details.append("\nСредняя оценка: ")
                        .append(String.format("%.2f", averageRating));
            }
        }

        detailsLabel.setText(details.toString());
    }

    @FXML
    private void handleAdd() {
        editEvent(null);
    }

    @FXML
    private void handleEdit() {
        TheatreEvent event = eventsTable.getSelectionModel().getSelectedItem();

        if (event == null) {
            showWarning("Выберите мероприятие.");
            return;
        }

        editEvent(event);
    }

    private void editEvent(TheatreEvent oldEvent) {
        Dialog<ButtonType> dialog = new Dialog<>();

        if (oldEvent == null) {
            dialog.setTitle("Новое мероприятие");
        } else {
            dialog.setTitle("Изменение мероприятия");
        }

        ButtonType saveButton = new ButtonType(
                "Сохранить",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField titleField = new TextField();
        ComboBox<String> typeCombo = new ComboBox<>(
                FXCollections.observableArrayList("Спектакль", "Концерт")
        );
        TextField directorField = new TextField();
        TextField premiereField = new TextField();
        TextField descriptionField = new TextField();
        TextField dateField = new TextField();

        ComboBox<Hall> hallCombo = new ComboBox<>(
                FXCollections.observableArrayList(HallManager.getHalls())
        );

        if (oldEvent == null) {
            typeCombo.setValue("Спектакль");
            dateField.setText(
                    LocalDateTime.now().plusDays(1).withSecond(0).withNano(0).toString()
            );

            if (!hallCombo.getItems().isEmpty()) {
                hallCombo.setValue(hallCombo.getItems().get(0));
            }
        } else {
            titleField.setText(oldEvent.getTitle());
            typeCombo.setValue(oldEvent.getType());
            directorField.setText(oldEvent.getDirector());
            premiereField.setText(
                    oldEvent.getPremiereDate() == null
                            ? ""
                            : oldEvent.getPremiereDate().toString()
            );
            descriptionField.setText(oldEvent.getDescription());
            dateField.setText(oldEvent.getDateTime().toString());
            hallCombo.setValue(HallManager.find(oldEvent.getHallId()));
        }

        GridPane form = new GridPane();
        form.setVgap(8);
        form.setHgap(10);

        form.addRow(0, new Label("Название"), titleField);
        form.addRow(1, new Label("Тип"), typeCombo);
        form.addRow(2, new Label("Режиссёр"), directorField);
        form.addRow(3, new Label("Дата премьеры (ГГГГ-ММ-ДД)"), premiereField);
        form.addRow(4, new Label("Описание"), descriptionField);
        form.addRow(5, new Label("Дата и время (ГГГГ-ММ-ДДTЧЧ:ММ)"), dateField);
        form.addRow(6, new Label("Зал"), hallCombo);

        dialog.getDialogPane().setContent(form);

        dialog.showAndWait().ifPresent(button -> {
            if (button != saveButton) {
                return;
            }

            try {
                String title = titleField.getText().trim();
                String type = typeCombo.getValue();
                Hall hall = hallCombo.getValue();

                if (title.isBlank() || hall == null) {
                    throw new IllegalArgumentException("Укажите название и зал.");
                }

                LocalDate premiereDate = null;

                if (!premiereField.getText().isBlank()) {
                    premiereDate = LocalDate.parse(premiereField.getText());
                }

                if (type.equals("Спектакль")
                        && (directorField.getText().isBlank() || premiereDate == null)) {
                    throw new IllegalArgumentException(
                            "Для спектакля укажите режиссёра и дату премьеры."
                    );
                }

                LocalDateTime dateTime = LocalDateTime.parse(dateField.getText());

                if (oldEvent == null) {
                    TheatreEvent event = new TheatreEvent(
                            EventManager.nextId(),
                            title,
                            type,
                            directorField.getText(),
                            premiereDate,
                            descriptionField.getText(),
                            dateTime,
                            hall.getId()
                    );

                    EventManager.add(event);
                } else {
                    oldEvent.update(
                            title,
                            type,
                            directorField.getText(),
                            premiereDate,
                            descriptionField.getText(),
                            dateTime,
                            hall.getId()
                    );

                    EventManager.update(oldEvent);
                }

                loadEvents();

            } catch (Exception e) {
                showWarning("Проверьте заполненные поля: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleDelete() {
        TheatreEvent event = eventsTable.getSelectionModel().getSelectedItem();

        if (event == null) {
            showWarning("Выберите мероприятие.");
            return;
        }

        boolean hasTickets = TicketManager.hasTicketsForEvent(event.getId());
        boolean hasRoles = !RoleAssignmentManager.forEvent(event.getId()).isEmpty();
        boolean hasReviews = false;

        for (Review review : ReviewManager.getAll()) {
            if (review.getEventId() == event.getId()) {
                hasReviews = true;
                break;
            }
        }

        if (hasTickets || hasRoles || hasReviews) {
            showWarning(
                    "Нельзя удалить мероприятие, если по нему уже есть билеты, "
                            + "распределение ролей или отзывы."
            );
            return;
        }

        EventManager.delete(event.getId());
        loadEvents();
        detailsLabel.setText("");
    }

    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }
}

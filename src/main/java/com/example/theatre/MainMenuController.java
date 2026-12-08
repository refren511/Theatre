package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class MainMenuController {
    @FXML private TabPane tabPane;
    @FXML private Label userLabel;

    private UserAccount currentUser;
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML
    public void initialize() {
        EventManager.loadEvents();
        ActorManager.loadActors();
        TicketManager.loadTickets();
        ReviewManager.loadReviews();
        RoleAssignmentManager.loadAssignments();
    }

    public void setCurrentUser(UserAccount user) {
        currentUser = user;
        userLabel.setText("Пользователь: " + user.getUsername() + " (" + user.getRole() + ")");
        buildTabs();
    }

    private void buildTabs() {
        tabPane.getTabs().clear();
        tabPane.getTabs().add(new Tab("Мероприятия", eventsPane()));
        tabPane.getTabs().add(new Tab("Актёры", actorsPane()));
        tabPane.getTabs().add(new Tab("Билеты", ticketsPane()));
        tabPane.getTabs().add(new Tab("Отзывы", reviewsPane()));
        tabPane.getTabs().add(new Tab("Аналитика", analyticsPane()));
    }

    private boolean admin() { return currentUser.getRole() == Role.ADMIN; }
    private boolean staff() { return admin() || currentUser.getRole() == Role.CASHIER; }

    private VBox page(Node... nodes) {
        VBox box = new VBox(10, nodes);
        box.setPadding(new Insets(14));
        return box;
    }

    private Tab tab(String title, Node content) {
        Tab tab = new Tab(title, content);
        tab.setClosable(false);
        return tab;
    }

    private void info(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void error(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle("Подтверждение");
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private TableColumn<TheatreEvent, String> eventColumn(String title, String property, int width) {
        TableColumn<TheatreEvent, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        return column;
    }

    private TableView<TheatreEvent> createEventTable() {
        TableView<TheatreEvent> table = new TableView<>();
        table.getColumns().add(eventColumn("Название", "title", 190));
        table.getColumns().add(eventColumn("Тип", "type", 100));
        TableColumn<TheatreEvent, String> date = new TableColumn<>("Дата и время");
        date.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDateTime().format(dateFormat)));
        date.setPrefWidth(145);
        table.getColumns().add(date);
        table.getColumns().add(eventColumn("Зал", "hall", 120));
        table.getColumns().add(eventColumn("Режиссёр", "director", 120));
        return table;
    }

    private VBox eventsPane() {
        TableView<TheatreEvent> table = createEventTable();
        TextField search = new TextField();
        search.setPromptText("Поиск по названию, типу или залу");
        FilteredList<TheatreEvent> filtered = new FilteredList<>(EventManager.getAllEvents(), e -> true);
        search.textProperty().addListener((obs, oldValue, newValue) -> {
            String query = newValue == null ? "" : newValue.toLowerCase();
            filtered.setPredicate(event -> (event.getTitle() + " " + event.getType() + " " + event.getHall()).toLowerCase().contains(query));
        });
        table.setItems(filtered);

        Button details = new Button("Подробнее");
        details.setOnAction(e -> {
            TheatreEvent selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) showEventDetails(selected);
        });
        Button buy = new Button("Купить билет");
        buy.setOnAction(e -> {
            TheatreEvent selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) purchaseTicket(selected);
        });

        HBox buttons = new HBox(8, details, buy);
        if (admin()) {
            Button add = new Button("Добавить");
            add.setOnAction(e -> {
                TheatreEvent event = eventDialog(null);
                if (event != null) EventManager.addEvent(event);
            });
            Button edit = new Button("Изменить");
            edit.setOnAction(e -> {
                TheatreEvent event = table.getSelectionModel().getSelectedItem();
                if (event != null && eventDialog(event)) EventManager.saveEvents();
            });
            Button assign = new Button("Назначить актёра");
            assign.setOnAction(e -> {
                TheatreEvent event = table.getSelectionModel().getSelectedItem();
                if (event != null) assignActor(event);
            });
            Button delete = new Button("Удалить");
            delete.setOnAction(e -> deleteEvent(table.getSelectionModel().getSelectedItem()));
            buttons.getChildren().addAll(add, edit, assign, delete);
        }
        return page(new Label("Репертуар и расписание"), search, table, buttons);
    }

    private boolean eventDialog(TheatreEvent old) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(old == null ? "Добавление мероприятия" : "Изменение мероприятия");
        ButtonType save = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        TextField title = new TextField(old == null ? "" : old.getTitle());
        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList("Спектакль", "Концерт"));
        type.setValue(old == null ? "Спектакль" : old.getType());
        DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        TextField date = new TextField(old == null ? LocalDateTime.now().plusDays(1).withHour(19).withMinute(0).format(inputFormat) : old.getDateTime().format(inputFormat));
        TextField hall = new TextField(old == null ? "Большой зал" : old.getHall());
        TextField director = new TextField(old == null ? "" : old.getDirector());
        TextField premiere = new TextField(old == null ? "" : old.getPremiereDate());
        TextField description = new TextField(old == null ? "" : old.getDescription());
        TextField capacity = new TextField(old == null ? "100" : String.valueOf(old.getCapacity()));
        TextField price = new TextField(old == null ? "1000" : String.valueOf(old.getBasePrice()));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12));
        String[] labels = {"Название", "Тип", "Дата (гггг-ММ-дд ЧЧ:мм)", "Зал", "Режиссёр", "Дата премьеры", "Описание", "Количество мест", "Базовая цена"};
        Node[] fields = {title, type, date, hall, director, premiere, description, capacity, price};
        for (int i = 0; i < labels.length; i++) {
            grid.add(new Label(labels[i]), 0, i);
            grid.add(fields[i], 1, i);
        }
        dialog.getDialogPane().setContent(grid);

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != save) return false;
        try {
            if (title.getText().isBlank() || hall.getText().isBlank()) throw new IllegalArgumentException("Название и зал обязательны.");
            LocalDateTime dateTime = LocalDateTime.parse(date.getText(), inputFormat);
            int seats = Integer.parseInt(capacity.getText());
            double basePrice = Double.parseDouble(price.getText());
            if (seats < 1 || basePrice < 0) throw new IllegalArgumentException("Количество мест должно быть положительным, цена — неотрицательной.");
            if (old == null) {
                EventManager.addEvent(new TheatreEvent(EventManager.nextId(), title.getText().trim(), type.getValue(),
                        dateTime, hall.getText().trim(), director.getText(), premiere.getText(),
                        description.getText(), seats, basePrice));
            } else {
                old.update(title.getText().trim(), type.getValue(), dateTime, hall.getText().trim(),
                        director.getText(), premiere.getText(), description.getText(), seats, basePrice);
            }
            return true;
        } catch (Exception ex) {
            error("Проверка данных", ex.getMessage() == null ? "Проверьте введённые данные." : ex.getMessage());
            return false;
        }
    }

    private void deleteEvent(TheatreEvent event) {
        if (event == null) return;
        boolean hasTickets = TicketManager.getAllTickets().stream().anyMatch(t -> t.getEventId() == event.getId() && !t.isReturned());
        if (hasTickets) {
            error("Удаление невозможно", "На мероприятие уже проданы билеты.");
            return;
        }
        if (confirm("Удалить мероприятие «" + event.getTitle() + "»?")) {
            EventManager.deleteEvent(event);
        }
    }

    private void showEventDetails(TheatreEvent event) {
        StringBuilder text = new StringBuilder();
        text.append("Тип: ").append(event.getType()).append("\n");
        text.append("Дата: ").append(event.getDateTime().format(dateFormat)).append("\n");
        text.append("Зал: ").append(event.getHall()).append("\n");
        if (event.getType().equals("Спектакль")) {
            text.append("Режиссёр: ").append(event.getDirector()).append("\n");
            text.append("Премьера: ").append(event.getPremiereDate()).append("\n");
        }
        text.append("Описание: ").append(event.getDescription()).append("\n\nСостав:\n");
        boolean hasCast = false;
        for (RoleAssignment assignment : RoleAssignmentManager.getAllAssignments()) {
            if (assignment.getEventId() == event.getId()) {
                Actor actor = ActorManager.getAllActors().stream().filter(a -> a.getId() == assignment.getActorId()).findFirst().orElse(null);
                text.append(assignment.getRoleName()).append(" — ").append(actor == null ? "Актёр не найден" : actor.getFullName()).append("\n");
                hasCast = true;
            }
        }
        if (!hasCast) text.append("Распределение ролей ещё не выполнено.\n");
        text.append("\nОтзывы:\n");
        List<Review> reviews = ReviewManager.getAllReviews().stream().filter(r -> r.getEventId() == event.getId()).toList();
        if (reviews.isEmpty()) text.append("Отзывов пока нет.");
        else {
            for (Review review : reviews) text.append(review.getUsername()).append(" — ").append(review.getRating()).append("/5: ").append(review.getText()).append("\n");
            text.append("Средняя оценка: ").append(String.format("%.1f", ReviewManager.averageRating(event.getId())));
        }
        info(event.getTitle(), text.toString());
    }

    private void assignActor(TheatreEvent event) {
        if (!event.getType().equals("Спектакль")) {
            info("Распределение ролей", "Роли назначаются только для спектаклей.");
            return;
        }
        if (ActorManager.getAllActors().isEmpty()) {
            error("Нет актёров", "Сначала добавьте актёров.");
            return;
        }
        ChoiceDialog<Actor> actorDialog = new ChoiceDialog<>(ActorManager.getAllActors().get(0), ActorManager.getAllActors());
        actorDialog.setTitle("Распределение ролей");
        actorDialog.setHeaderText("Выберите актёра для спектакля «" + event.getTitle() + "»");
        actorDialog.setContentText("Актёр:");
        Optional<Actor> actor = actorDialog.showAndWait();
        if (actor.isEmpty()) return;
        TextInputDialog roleDialog = new TextInputDialog();
        roleDialog.setTitle("Распределение ролей");
        roleDialog.setHeaderText("Введите название роли");
        roleDialog.setContentText("Роль:");
        Optional<String> role = roleDialog.showAndWait();
        if (role.isEmpty() || role.get().isBlank()) return;
        if (!RoleAssignmentManager.addAssignment(new RoleAssignment(event.getId(), actor.get().getId(), role.get().trim()))) {
            error("Назначение не выполнено", "Этот актёр или название роли уже используются в выбранном спектакле.");
        }
    }

    private VBox actorsPane() {
        TableView<Actor> table = new TableView<>();
        TableColumn<Actor, Long> id = new TableColumn<>("ID");
        id.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Actor, String> name = new TableColumn<>("ФИО");
        name.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        TableColumn<Actor, String> experience = new TableColumn<>("Стаж");
        experience.setCellValueFactory(new PropertyValueFactory<>("experience"));
        TableColumn<Actor, String> roles = new TableColumn<>("Основные роли");
        roles.setCellValueFactory(new PropertyValueFactory<>("mainRoles"));
        table.getColumns().addAll(id, name, experience, roles);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setItems(ActorManager.getAllActors());

        if (!admin()) return page(new Label("Список актёров"), table);
        Button add = new Button("Добавить");
        add.setOnAction(e -> {
            Actor actor = actorDialog(null);
            if (actor != null) ActorManager.addActor(actor);
        });
        Button edit = new Button("Изменить");
        edit.setOnAction(e -> {
            Actor actor = table.getSelectionModel().getSelectedItem();
            if (actor != null && actorDialog(actor) != null) ActorManager.saveActors();
        });
        Button delete = new Button("Удалить");
        delete.setOnAction(e -> {
            Actor actor = table.getSelectionModel().getSelectedItem();
            if (actor == null) return;
            boolean assigned = RoleAssignmentManager.getAllAssignments().stream().anyMatch(a -> a.getActorId() == actor.getId());
            if (assigned) error("Удаление невозможно", "Сначала снимите актёра со всех ролей.");
            else if (confirm("Удалить актёра «" + actor.getFullName() + "»?")) ActorManager.deleteActor(actor);
        });
        return page(new Label("Список актёров"), table, new HBox(8, add, edit, delete));
    }

    private Actor actorDialog(Actor old) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(old == null ? "Новый актёр" : "Изменение данных актёра");
        ButtonType save = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        TextField name = new TextField(old == null ? "" : old.getFullName());
        TextField experience = new TextField(old == null ? "" : old.getExperience());
        TextField roles = new TextField(old == null ? "" : old.getMainRoles());
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(8); grid.setPadding(new Insets(12));
        grid.add(new Label("ФИО"), 0, 0); grid.add(name, 1, 0);
        grid.add(new Label("Стаж"), 0, 1); grid.add(experience, 1, 1);
        grid.add(new Label("Основные роли"), 0, 2); grid.add(roles, 1, 2);
        dialog.getDialogPane().setContent(grid);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != save) return null;
        if (name.getText().isBlank()) { error("Проверка данных", "Введите ФИО актёра."); return null; }
        if (old == null) return new Actor(ActorManager.nextId(), name.getText().trim(), experience.getText(), roles.getText());
        old.update(name.getText().trim(), experience.getText(), roles.getText());
        return old;
    }

    private VBox ticketsPane() {
        TableView<Ticket> table = new TableView<>();
        TableColumn<Ticket, Long> id = new TableColumn<>("Номер");
        id.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Ticket, String> event = new TableColumn<>("Мероприятие");
        event.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(eventTitle(c.getValue().getEventId())));
        TableColumn<Ticket, String> owner = new TableColumn<>("Покупатель");
        owner.setCellValueFactory(new PropertyValueFactory<>("username"));
        TableColumn<Ticket, String> seat = new TableColumn<>("Место");
        seat.setCellValueFactory(new PropertyValueFactory<>("seat"));
        TableColumn<Ticket, String> price = new TableColumn<>("Цена");
        price.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f руб.", c.getValue().getPrice())));
        TableColumn<Ticket, String> status = new TableColumn<>("Статус");
        status.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().isReturned() ? "Возвращён" : "Действует"));
        table.getColumns().addAll(id, event, owner, seat, price, status);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        refreshTickets(table);

        Button refund = new Button("Вернуть билет");
        refund.setOnAction(e -> {
            Ticket ticket = table.getSelectionModel().getSelectedItem();
            if (ticket == null) return;
            if (!staff() && !ticket.getUsername().equals(currentUser.getUsername())) {
                error("Нет доступа", "Вы можете вернуть только свой билет.");
                return;
            }
            if (confirm("Оформить возврат билета №" + ticket.getId() + "?")) {
                if (!TicketManager.refundTicket(ticket)) error("Возврат невозможен", "Билет уже возвращён или мероприятие началось.");
                refreshTickets(table);
            }
        });
        return page(new Label("Проданные билеты"), table, refund);
    }

    private void refreshTickets(TableView<Ticket> table) {
        if (staff()) table.setItems(FXCollections.observableArrayList(TicketManager.getAllTickets()));
        else table.setItems(FXCollections.observableArrayList(TicketManager.getAllTickets().stream()
                .filter(t -> t.getUsername().equals(currentUser.getUsername())).toList()));
    }

    private String eventTitle(long eventId) {
        TheatreEvent event = EventManager.findById(eventId);
        return event == null ? "Мероприятие удалено" : event.getTitle();
    }

    private void purchaseTicket(TheatreEvent event) {
        List<String> seats = TicketManager.getFreeSeats(event);
        if (seats.isEmpty()) { info("Покупка билета", "Свободных мест не осталось."); return; }
        ChoiceDialog<String> dialog = new ChoiceDialog<>(seats.get(0), seats);
        dialog.setTitle("Покупка билета");
        dialog.setHeaderText("Выберите свободное место: " + event.getTitle());
        dialog.setContentText("Место:");
        Optional<String> selected = dialog.showAndWait();
        if (selected.isEmpty()) return;
        double price = TicketManager.getPrice(event, selected.get());
        if (confirm("Стоимость билета: " + String.format("%.2f руб.", price) + ". Подтвердить покупку?")) {
            TicketManager.buyTicket(new Ticket(TicketManager.nextId(), event.getId(), currentUser.getUsername(), selected.get(), price, false));
            info("Покупка билета", "Билет успешно оформлен.");
        }
    }

    private VBox reviewsPane() {
        TableView<Review> table = new TableView<>();
        TableColumn<Review, String> event = new TableColumn<>("Мероприятие");
        event.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(eventTitle(c.getValue().getEventId())));
        TableColumn<Review, String> user = new TableColumn<>("Пользователь");
        user.setCellValueFactory(new PropertyValueFactory<>("username"));
        TableColumn<Review, Integer> rating = new TableColumn<>("Оценка");
        rating.setCellValueFactory(new PropertyValueFactory<>("rating"));
        TableColumn<Review, String> text = new TableColumn<>("Отзыв");
        text.setCellValueFactory(new PropertyValueFactory<>("text"));
        table.getColumns().addAll(event, user, rating, text);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setItems(ReviewManager.getAllReviews());
        Button add = new Button("Оставить отзыв");
        add.setOnAction(e -> addReview());
        return page(new Label("Отзывы зрителей"), table, add);
    }

    private void addReview() {
        List<TheatreEvent> eligible = EventManager.getAllEvents().stream().filter(event ->
                !event.getDateTime().isAfter(LocalDateTime.now()) &&
                TicketManager.getAllTickets().stream().anyMatch(ticket ->
                        ticket.getEventId() == event.getId() &&
                        ticket.getUsername().equals(currentUser.getUsername()) && !ticket.isReturned())).toList();
        if (eligible.isEmpty()) {
            info("Отзыв", "Оставить отзыв можно после посещения мероприятия, на которое у вас есть билет.");
            return;
        }
        ChoiceDialog<TheatreEvent> eventDialog = new ChoiceDialog<>(eligible.get(0), eligible);
        eventDialog.setTitle("Новый отзыв");
        eventDialog.setHeaderText("Выберите мероприятие");
        Optional<TheatreEvent> selected = eventDialog.showAndWait();
        if (selected.isEmpty()) return;
        ChoiceDialog<Integer> ratingDialog = new ChoiceDialog<>(5, List.of(5, 4, 3, 2, 1));
        ratingDialog.setTitle("Оценка");
        ratingDialog.setHeaderText("Поставьте оценку от 1 до 5");
        Optional<Integer> rating = ratingDialog.showAndWait();
        if (rating.isEmpty()) return;
        TextInputDialog textDialog = new TextInputDialog();
        textDialog.setTitle("Отзыв");
        textDialog.setHeaderText("Напишите отзыв о мероприятии");
        Optional<String> text = textDialog.showAndWait();
        if (text.isEmpty() || text.get().isBlank()) { error("Отзыв", "Текст отзыва не должен быть пустым."); return; }
        if (!ReviewManager.addReview(new Review(selected.get().getId(), currentUser.getUsername(), rating.get(), text.get().trim()))) {
            error("Отзыв", "Вы уже оставляли отзыв об этом мероприятии.");
        }
    }

    private VBox analyticsPane() {
        ComboBox<TheatreEvent> eventBox = new ComboBox<>(EventManager.getAllEvents());
        if (!EventManager.getAllEvents().isEmpty()) eventBox.setValue(EventManager.getAllEvents().get(0));
        Label sold = new Label("Продано билетов: —");
        Label occupancy = new Label("Заполняемость: —");
        Label average = new Label("Средняя оценка: —");
        Button calculate = new Button("Рассчитать");
        calculate.setOnAction(e -> {
            TheatreEvent event = eventBox.getValue();
            if (event == null) return;
            long count = TicketManager.getAllTickets().stream().filter(t -> t.getEventId() == event.getId() && !t.isReturned()).count();
            double percent = event.getCapacity() == 0 ? 0 : count * 100.0 / event.getCapacity();
            double rating = ReviewManager.averageRating(event.getId());
            sold.setText("Продано билетов: " + count);
            occupancy.setText("Заполняемость зала: " + String.format("%.1f%%", percent));
            average.setText(rating == 0 ? "Средняя оценка: пока нет отзывов" : "Средняя оценка: " + String.format("%.1f из 5", rating));
        });
        return page(new Label("Анализ популярности мероприятия"), eventBox, calculate, sold, occupancy, average);
    }

    @FXML
    private void handleAbout() {
        info("О программе", "Учебная система учёта театральных мероприятий. Данные хранятся в текстовых файлах TXT.");
    }

    @FXML
    private void handleClose() {
        if (confirm("Закрыть программу?")) System.exit(0);
    }
}
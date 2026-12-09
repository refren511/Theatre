package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.TilePane;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TicketsController {

    @FXML private ComboBox<TheatreEvent> eventCombo;
    @FXML private ComboBox<Seat> seatCombo;
    @FXML private TableView<Ticket> ticketsTable;
    @FXML private TableColumn<Ticket, Integer> idCol;
    @FXML private TableColumn<Ticket, Integer> eventIdCol;
    @FXML private TableColumn<Ticket, String> seatCol;
    @FXML private TableColumn<Ticket, String> buyerCol;
    @FXML private TableColumn<Ticket, String> statusCol;
    @FXML private TableColumn<Ticket, String> priceCol;
    @FXML private Label hallInfo;
    @FXML private TilePane seatPane;

    @FXML
    public void initialize() {
        eventCombo.setItems(FXCollections.observableArrayList(EventManager.getAll()));
        eventCombo.valueProperty().addListener((observable, oldEvent, newEvent) -> loadSeats());

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        eventIdCol.setCellValueFactory(new PropertyValueFactory<>("eventId"));
        seatCol.setCellValueFactory(new PropertyValueFactory<>("seatId"));
        buyerCol.setCellValueFactory(new PropertyValueFactory<>("buyerLogin"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        priceCol.setCellValueFactory(new PropertyValueFactory<>("priceText"));

        refreshTickets();
    }

    private void loadSeats() {
        seatCombo.getItems().clear();
        seatPane.getChildren().clear();

        TheatreEvent event = eventCombo.getValue();
        if (event == null) {
            hallInfo.setText("Выберите мероприятие.");
            return;
        }

        Hall hall = HallManager.find(event.getHallId());
        List<Seat> freeSeats = new ArrayList<>();
        int occupiedSeats = 0;

        for (Seat seat : HallManager.getSeats(event.getHallId())) {
            boolean taken = TicketManager.isTaken(event.getId(), seat.getId());

            Button seatButton = new Button(
                    "Р" + seat.getRow() + " М" + seat.getNumber()
                            + "\n" + seat.getCategory()
            );
            seatButton.setPrefSize(88, 52);

            if (taken) {
                seatButton.setDisable(true);
                seatButton.setStyle("-fx-background-color: #e7a5a5;");
                occupiedSeats++;
            } else {
                seatButton.setStyle("-fx-background-color: #b9e5c4;");
                freeSeats.add(seat);
                seatButton.setOnAction(eventAction -> seatCombo.setValue(seat));
            }

            seatPane.getChildren().add(seatButton);
        }

        seatCombo.setItems(FXCollections.observableArrayList(freeSeats));

        String hallName = hall == null ? "Зал" : hall.getName();
        hallInfo.setText(
                hallName + ": свободно " + freeSeats.size()
                        + ", занято " + occupiedSeats
                        + " из " + HallManager.capacity(event.getHallId())
                        + ". Нажмите на свободное место."
        );
    }

    @FXML
    private void handleBuy() {
        try {
            TheatreEvent event = eventCombo.getValue();
            Seat seat = seatCombo.getValue();

            if (event == null || seat == null) {
                throw new IllegalArgumentException("Выберите мероприятие и свободное место.");
            }

            if (!event.getDateTime().isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("Мероприятие уже началось.");
            }

            double price = PriceManager.getPrice(event.getId(), seat.getCategory());
            if (price <= 0) {
                throw new IllegalArgumentException("Для этой категории не задана цена.");
            }

            Alert confirmation = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    "Купить " + seat + " за " + price + " ₽?"
            );

            if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                return;
            }

            TicketManager.buy(
                    event.getId(),
                    seat.getId(),
                    Session.getUser().getLogin(),
                    price
            );

            loadSeats();
            refreshTickets();

            new Alert(Alert.AlertType.INFORMATION, "Билет оформлен.").showAndWait();

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleRefund() {
        Ticket ticket = ticketsTable.getSelectionModel().getSelectedItem();

        if (ticket == null) {
            new Alert(Alert.AlertType.WARNING, "Выберите билет.").showAndWait();
            return;
        }

        String role = Session.getUser().getRole();
        boolean cashier = role.equals("cashier") || role.equals("admin");

        try {
            boolean refunded = TicketManager.refund(
                    ticket.getId(),
                    Session.getUser().getLogin(),
                    cashier
            );

            if (refunded) {
                refreshTickets();
                loadSeats();
            } else {
                new Alert(
                        Alert.AlertType.WARNING,
                        "Билет не найден или уже возвращён."
                ).showAndWait();
            }

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void refreshTickets() {
        String role = Session.getUser().getRole();
        String login = Session.getUser().getLogin();

        List<Ticket> tickets = TicketManager.getAll();

        if (role.equals("viewer")) {
            List<Ticket> userTickets = new ArrayList<>();

            for (Ticket ticket : tickets) {
                if (ticket.getBuyerLogin().equals(login)) {
                    userTickets.add(ticket);
                }
            }

            tickets = userTickets;
        }

        ticketsTable.setItems(FXCollections.observableArrayList(tickets));
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}

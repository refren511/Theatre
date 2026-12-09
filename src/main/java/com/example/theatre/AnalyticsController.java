package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.List;

public class AnalyticsController {

    @FXML private TableView<Popularity> statsTable;
    @FXML private TableColumn<Popularity, String> titleCol;
    @FXML private TableColumn<Popularity, String> occupancyCol;
    @FXML private TableColumn<Popularity, String> ratingCol;
    @FXML private TableColumn<Popularity, Integer> soldCol;
    @FXML private TableColumn<Popularity, Integer> capacityCol;

    @FXML
    public void initialize() {
        titleCol.setCellValueFactory(new PropertyValueFactory<>("eventTitle"));
        soldCol.setCellValueFactory(new PropertyValueFactory<>("sold"));
        capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        occupancyCol.setCellValueFactory(new PropertyValueFactory<>("occupancyText"));
        ratingCol.setCellValueFactory(new PropertyValueFactory<>("ratingText"));

        refresh();
    }

    @FXML
    private void handleRefresh() {
        refresh();
    }

    private void refresh() {
        List<Popularity> rows = new ArrayList<>();

        for (TheatreEvent event : EventManager.getAll()) {
            if (!event.getType().equals("Спектакль")) {
                continue;
            }

            int sold = 0;

            for (Ticket ticket : TicketManager.forEvent(event.getId())) {
                if (ticket.getStatus().equals("Продан")) {
                    sold++;
                }
            }

            int capacity = HallManager.capacity(event.getHallId());
            double occupancy = 0;

            if (capacity > 0) {
                occupancy = (double) sold / capacity * 100;
            }

            double rating = ReviewManager.average(event.getId());

            rows.add(new Popularity(
                    event.getTitle(),
                    sold,
                    capacity,
                    occupancy,
                    rating
            ));
        }

        statsTable.setItems(FXCollections.observableArrayList(rows));
    }
}

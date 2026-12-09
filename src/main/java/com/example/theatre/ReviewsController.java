package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.List;

public class ReviewsController {

    @FXML private ComboBox<TheatreEvent> eventCombo;
    @FXML private ComboBox<Integer> ratingCombo;
    @FXML private TextArea reviewText;
    @FXML private TableView<Review> reviewsTable;
    @FXML private TableColumn<Review, Integer> ratingCol;
    @FXML private TableColumn<Review, String> loginCol;
    @FXML private TableColumn<Review, String> textCol;
    @FXML private TableColumn<Review, String> dateCol;
    @FXML private Button addButton;

    @FXML
    public void initialize() {
        List<TheatreEvent> plays = new ArrayList<>();

        for (TheatreEvent event : EventManager.getAll()) {
            if (event.getType().equals("Спектакль")) {
                plays.add(event);
            }
        }

        eventCombo.setItems(FXCollections.observableArrayList(plays));
        ratingCombo.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        ratingCombo.setValue(5);

        ratingCol.setCellValueFactory(new PropertyValueFactory<>("rating"));
        loginCol.setCellValueFactory(new PropertyValueFactory<>("login"));
        textCol.setCellValueFactory(new PropertyValueFactory<>("text"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        eventCombo.valueProperty().addListener(
                (observable, oldEvent, newEvent) -> load()
        );

        addButton.setDisable(!Session.getUser().getRole().equals("viewer"));
        load();
    }

    private void load() {
        TheatreEvent event = eventCombo.getValue();

        if (event == null) {
            reviewsTable.getItems().clear();
            return;
        }

        List<Review> eventReviews = new ArrayList<>();

        for (Review review : ReviewManager.getAll()) {
            if (review.getEventId() == event.getId()) {
                eventReviews.add(review);
            }
        }

        reviewsTable.setItems(FXCollections.observableArrayList(eventReviews));

        Review myReview = ReviewManager.findByUser(
                event.getId(),
                Session.getUser().getLogin()
        );

        if (myReview == null) {
            ratingCombo.setValue(5);
            reviewText.clear();
            addButton.setText("Оставить отзыв");
        } else {
            ratingCombo.setValue(myReview.getRating());
            reviewText.setText(myReview.getText());
            addButton.setText("Изменить отзыв");
        }
    }

    @FXML
    private void handleAdd() {
        try {
            TheatreEvent event = eventCombo.getValue();
            Integer rating = ratingCombo.getValue();

            if (event == null || rating == null) {
                throw new IllegalArgumentException("Выберите спектакль и оценку.");
            }

            ReviewManager.add(
                    event.getId(),
                    Session.getUser().getLogin(),
                    rating,
                    reviewText.getText()
            );

            reviewText.clear();
            load();

            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Отзыв сохранён."
            ).showAndWait();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
}

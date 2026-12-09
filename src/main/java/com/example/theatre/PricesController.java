package com.example.theatre;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.Map;

public class PricesController {

    @FXML private ComboBox<TheatreEvent> eventCombo;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private TextField priceField;
    @FXML private ListView<String> priceList;

    @FXML
    public void initialize() {
        eventCombo.setItems(FXCollections.observableArrayList(EventManager.getAll()));
        categoryCombo.setItems(FXCollections.observableArrayList(HallManager.getCategories()));

        eventCombo.valueProperty().addListener(
                (observable, oldEvent, newEvent) -> refresh()
        );

        refresh();
    }

    @FXML
    private void handleSave() {
        try {
            TheatreEvent event = eventCombo.getValue();
            String category = categoryCombo.getValue();

            if (event == null || category == null) {
                throw new IllegalArgumentException("Выберите мероприятие и категорию.");
            }

            double price = Double.parseDouble(
                    priceField.getText().replace(',', '.')
            );

            if (price <= 0) {
                throw new IllegalArgumentException("Цена должна быть больше нуля.");
            }

            PriceManager.setPrice(event.getId(), category, price);

            refresh();
            priceField.clear();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    private void refresh() {
        priceList.getItems().clear();

        TheatreEvent event = eventCombo.getValue();
        if (event == null) {
            return;
        }

        Map<String, Double> prices = PriceManager.getPrices(event.getId());

        for (Map.Entry<String, Double> entry : prices.entrySet()) {
            String priceText;

            if (entry.getValue() == 0) {
                priceText = "не задана";
            } else {
                priceText = entry.getValue() + " ₽";
            }

            priceList.getItems().add(entry.getKey() + " — " + priceText);
        }
    }
}

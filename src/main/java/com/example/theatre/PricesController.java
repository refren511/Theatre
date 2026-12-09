package com.example.theatre;
import javafx.collections.FXCollections;import javafx.fxml.FXML;import javafx.scene.control.*;
public class PricesController {
    @FXML private ComboBox<TheatreEvent> eventCombo;@FXML private ComboBox<String> categoryCombo;@FXML private TextField priceField;@FXML private ListView<String> priceList;
    @FXML public void initialize(){eventCombo.setItems(FXCollections.observableArrayList(EventManager.getAll()));categoryCombo.setItems(FXCollections.observableArrayList(HallManager.getCategories()));eventCombo.valueProperty().addListener((o,a,b)->refresh());refresh();}
    @FXML private void handleSave(){try{if(eventCombo.getValue()==null||categoryCombo.getValue()==null)throw new IllegalArgumentException("Выберите мероприятие и категорию.");double p=Double.parseDouble(priceField.getText().replace(',','.'));if(p<=0)throw new IllegalArgumentException("Цена должна быть больше нуля.");PriceManager.setPrice(eventCombo.getValue().getId(),categoryCombo.getValue(),p);refresh();priceField.clear();}catch(Exception e){new Alert(Alert.AlertType.ERROR,e.getMessage()).showAndWait();}}
    private void refresh(){priceList.getItems().clear();if(eventCombo.getValue()!=null)PriceManager.getPrices(eventCombo.getValue().getId()).forEach((k,v)->priceList.getItems().add(k+" — "+(v==0?"не задана":v+" ₽")));}
}
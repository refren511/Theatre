package com.example.theatre;
import javafx.collections.FXCollections;import javafx.fxml.FXML;import javafx.scene.control.*;import javafx.scene.control.cell.PropertyValueFactory;
public class AnalyticsController {
    @FXML private TableView<Popularity> statsTable;@FXML private TableColumn<Popularity,String> titleCol,occupancyCol,ratingCol;@FXML private TableColumn<Popularity,Integer> soldCol,capacityCol;
    @FXML public void initialize(){titleCol.setCellValueFactory(new PropertyValueFactory<>("eventTitle"));soldCol.setCellValueFactory(new PropertyValueFactory<>("sold"));capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));occupancyCol.setCellValueFactory(new PropertyValueFactory<>("occupancyText"));ratingCol.setCellValueFactory(new PropertyValueFactory<>("ratingText"));refresh();}
    @FXML private void handleRefresh(){refresh();}
    private void refresh(){var rows=EventManager.getAll().stream().filter(e->e.getType().equals("Спектакль")).map(e->{int sold=(int)TicketManager.forEvent(e.getId()).stream().filter(t->t.getStatus().equals("Продан")).count();int cap=HallManager.capacity(e.getHallId());double occ=cap==0?0:(double)sold/cap*100;return new Popularity(e.getTitle(),sold,cap,occ,ReviewManager.average(e.getId()));}).toList();statsTable.setItems(FXCollections.observableArrayList(rows));}
}
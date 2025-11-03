package org.example.horse_race_database_system;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class TrainerWinningsController implements Initializable {

    @FXML private TableView<TrainerWinningsDTO> table;
    @FXML private TableColumn<TrainerWinningsDTO, String> trainerCol;
    @FXML private TableColumn<TrainerWinningsDTO, String> totalCol;

    private final ObservableList<TrainerWinningsDTO> rows = FXCollections.observableArrayList();
    private final GuestService guestService = new GuestService();
    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(Locale.US);

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        table.setItems(rows);
        trainerCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> cd.getValue().trainerName()));
        totalCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> CURRENCY.format(cd.getValue().totalPrize())));
        refresh();
    }

    @FXML
    private void refresh() {
        try {
            List<TrainerWinningsDTO> list = guestService.listTrainerWinnings();
            rows.setAll(list);
        } catch (Exception e) {
            Alert a = new Alert(Alert.AlertType.ERROR, "Failed: " + e.getMessage(), ButtonType.OK);
            a.setHeaderText(null);
            a.showAndWait();
        }
    }
}



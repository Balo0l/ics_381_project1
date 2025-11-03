package org.example.horse_race_database_system;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class WinningTrainersController implements Initializable {

    @FXML private TableView<WinningTrainerDTO> table;
    @FXML private TableColumn<WinningTrainerDTO, String> trainerCol;
    @FXML private TableColumn<WinningTrainerDTO, String> horseCol;
    @FXML private TableColumn<WinningTrainerDTO, String> raceCol;
    @FXML private TableColumn<WinningTrainerDTO, String> trackCol;
    @FXML private TableColumn<WinningTrainerDTO, String> dateCol;

    private final ObservableList<WinningTrainerDTO> rows = FXCollections.observableArrayList();
    private final GuestService guestService = new GuestService();
    private static final DateTimeFormatter DF = DateTimeFormatter.ISO_LOCAL_DATE;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        table.setItems(rows);
        trainerCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> cd.getValue().trainerName()));
        horseCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> cd.getValue().horseName()));
        raceCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> cd.getValue().raceName()));
        trackCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> cd.getValue().trackName()));
        dateCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> DF.format(cd.getValue().raceDate())));

        refresh();
    }

    @FXML
    private void refresh() {
        try {
            List<WinningTrainerDTO> list = guestService.listWinningTrainers();
            rows.setAll(list);
        } catch (Exception e) {
            Alert a = new Alert(Alert.AlertType.ERROR, "Failed: " + e.getMessage(), ButtonType.OK);
            a.setHeaderText(null);
            a.showAndWait();
        }
    }
}



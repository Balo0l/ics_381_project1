package org.example.horse_race_database_system;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class TrackStatsController implements Initializable {

    @FXML private TableView<TrackStatsDTO> table;
    @FXML private TableColumn<TrackStatsDTO, String> trackCol;
    @FXML private TableColumn<TrackStatsDTO, String> racesCol;
    @FXML private TableColumn<TrackStatsDTO, String> horsesCol;

    private final ObservableList<TrackStatsDTO> rows = FXCollections.observableArrayList();
    private final GuestService guestService = new GuestService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        table.setItems(rows);
        trackCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> cd.getValue().trackName()));
        racesCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> Integer.toString(cd.getValue().raceCount())));
        horsesCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> Integer.toString(cd.getValue().numHorses())));
        refresh();
    }

    @FXML
    private void refresh() {
        try {
            List<TrackStatsDTO> list = guestService.listTrackStats();
            rows.setAll(list);
        } catch (Exception e) {
            Alert a = new Alert(Alert.AlertType.ERROR, "Failed: " + e.getMessage(), ButtonType.OK);
            a.setHeaderText(null);
            a.showAndWait();
        }
    }
}



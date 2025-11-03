package org.example.horse_race_database_system;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class BrowseHorsesByOwnerController implements Initializable {

    @FXML private TextField lastNameField;
    @FXML private TableView<HorseWithTrainerDTO> table;
    @FXML private TableColumn<HorseWithTrainerDTO, String> horseIdCol;
    @FXML private TableColumn<HorseWithTrainerDTO, String> horseNameCol;
    @FXML private TableColumn<HorseWithTrainerDTO, String> trainerNameCol;

    private final ObservableList<HorseWithTrainerDTO> rows = FXCollections.observableArrayList();
    private final GuestService guestService = new GuestService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        table.setItems(rows);
        horseIdCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> cd.getValue().horseId()));
        horseNameCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> cd.getValue().horseName()));
        trainerNameCol.setCellValueFactory(cd -> javafx.beans.binding.Bindings.createStringBinding(() -> cd.getValue().trainerName()));
    }

    @FXML
    private void onSearch() {
        try {
            String ln = lastNameField.getText();
            List<HorseWithTrainerDTO> list = guestService.listHorsesByOwner(ln);
            rows.setAll(list);
        } catch (Exception e) {
            Alert a = new Alert(Alert.AlertType.ERROR, "Failed: " + e.getMessage(), ButtonType.OK);
            a.setHeaderText(null);
            a.showAndWait();
        }
    }
}



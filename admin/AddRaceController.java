package org.example.horse_race_database_system;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/** Controller for add_race.fxml */
public class AddRaceController implements Initializable {

    @FXML private TextField   raceNameField;
    @FXML private ComboBox<String> trackCombo;   // trackName
    @FXML private DatePicker raceDatePicker;
    @FXML private TextField  raceTimeField;      // "HH:mm"

    @FXML private TableView<RaceResultRow> resultsTable;
    @FXML private TableColumn<RaceResultRow, HorseOption> horseCol;
    @FXML private TableColumn<RaceResultRow, Integer>     positionCol;
    @FXML private TableColumn<RaceResultRow, BigDecimal>  prizeCol;

    @FXML private Label statusLabel;

    /* ===== Service ===== */
    private final AdminService adminService = new AdminService();

    /* ===== Table models ===== */
    public static class HorseOption {
        private final String id;   // VARCHAR(15) in schema
        private final String name;
        public HorseOption(String id, String name) { this.id = id; this.name = name; }
        public String getId() { return id; }
        public String getName() { return name; }
        @Override public String toString() { return name + " (" + id + ")"; }
    }

    public static class RaceResultRow {
        private final ObjectProperty<HorseOption> horse = new SimpleObjectProperty<>();
        private final IntegerProperty position = new SimpleIntegerProperty(1);
        private final ObjectProperty<BigDecimal> prize = new SimpleObjectProperty<>(BigDecimal.ZERO);

        public ObjectProperty<HorseOption> horseProperty() { return horse; }
        public IntegerProperty positionProperty() { return position; }
        public ObjectProperty<BigDecimal> prizeProperty() { return prize; }

        public HorseOption getHorse() { return horse.get(); }
        public void setHorse(HorseOption h) { horse.set(h); }

        public int getPosition() { return position.get(); }
        public void setPosition(int p) { position.set(p); }

        public BigDecimal getPrize() { return prize.get(); }
        public void setPrize(BigDecimal v) { prize.set(v); }
    }

    private final ObservableList<HorseOption> horseChoices = FXCollections.observableArrayList();
    private final ObservableList<RaceResultRow> rows = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load Tracks & Horses from DB
        try {
            var tracks = FXCollections.observableArrayList(adminService.listTrackNames());
            trackCombo.setItems(tracks);
        } catch (Exception e) {
            warn("Failed to load tracks: " + e.getMessage());
        }
        try {
            horseChoices.setAll(adminService.listHorses());
        } catch (Exception e) {
            warn("Failed to load horses: " + e.getMessage());
        }

        raceDatePicker.setValue(LocalDate.now());

        // Table
        resultsTable.setItems(rows);
        resultsTable.setEditable(true);

        // Horse column (ComboBox)
        horseCol.setCellValueFactory(data -> data.getValue().horseProperty());
        horseCol.setCellFactory(col -> new ComboBoxTableCell<>(new HorseOptionStringConverter(), horseChoices));
        horseCol.setOnEditCommit(ev -> {
            ev.getRowValue().setHorse(ev.getNewValue());
            resultsTable.refresh();
        });

        // Position (editable int)
        positionCol.setCellValueFactory(data -> data.getValue().positionProperty().asObject());
        positionCol.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverterSafe()));
        positionCol.setOnEditCommit(ev -> {
            int value = Math.max(1, ev.getNewValue() == null ? 1 : ev.getNewValue());
            ev.getRowValue().setPosition(value);
            resultsTable.refresh();
        });

        // Prize (editable decimal)
        prizeCol.setCellValueFactory(data -> data.getValue().prizeProperty());
        prizeCol.setCellFactory(TextFieldTableCell.forTableColumn(new BigDecimalStringConverterSafe()));
        prizeCol.setOnEditCommit(ev -> {
            var bd = ev.getNewValue() == null ? BigDecimal.ZERO : ev.getNewValue();
            if (bd.signum() < 0) bd = BigDecimal.ZERO;
            ev.getRowValue().setPrize(bd);
            resultsTable.refresh();
        });

        setStatus("Ready. Add result rows, fill the form, then click Save Race.");
    }

    /* ===== Buttons ===== */

    @FXML
    private void onAddResultRow() {
        rows.add(new RaceResultRow());
        setStatus("Added a result row.");
    }

    @FXML
    private void onRemoveSelectedRow() {
        var sel = resultsTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            rows.remove(sel);
            setStatus("Removed selected row.");
        } else {
            warn("Select a row to remove.");
        }
    }

    @FXML
    private void onSaveRace() {
        String raceName = notBlankOrNull(raceNameField.getText());
        String trackName = trackCombo.getValue();
        LocalDate raceDate = raceDatePicker.getValue();
        String raceTime = notBlankOrNull(raceTimeField.getText()); // "HH:mm"

        List<String> errors = new ArrayList<>();
        if (raceName == null) errors.add("Race Name is required.");
        if (trackName == null) errors.add("Track is required.");
        if (raceDate == null) errors.add("Race Date is required.");
        if (raceTime == null) errors.add("Race Time is required (HH:mm).");
        if (rows.isEmpty()) errors.add("Add at least one result row.");

        for (int i = 0; i < rows.size(); i++) {
            var r = rows.get(i);
            if (r.getHorse() == null) errors.add("Row " + (i + 1) + ": select a horse.");
            if (r.getPosition() < 1) errors.add("Row " + (i + 1) + ": position must be >= 1.");
            if (r.getPrize() == null || r.getPrize().signum() < 0) errors.add("Row " + (i + 1) + ": prize must be >= 0.");
        }
        // unique horse per race
        Set<String> uniqueHorseIds = new HashSet<>();
        for (var r : rows) {
            if (r.getHorse() != null && !uniqueHorseIds.add(r.getHorse().getId())) {
                errors.add("Duplicate horse in results: " + r.getHorse());
            }
        }
        if (!errors.isEmpty()) { warn(String.join("\n", errors)); return; }

        // Build DTOs
        RaceDTO race = new RaceDTO(raceName, trackName, raceDate, raceTime);
        List<RaceResultDTO> results = rows.stream()
                .map(r -> new RaceResultDTO(r.getHorse().getId(), r.getPosition(), r.getPrize()))
                .collect(Collectors.toList());

        // Persist
        try {
            String newRaceId = adminService.addRaceWithResults(race, results);
            setStatus("Saved race " + newRaceId + " with " + results.size() + " results.");
            clearForm();
        } catch (Exception ex) {
            warn("Failed to save race: " + ex.getMessage());
        }
    }

    /* ===== Helpers & DTOs ===== */

    private void clearForm() {
        raceNameField.clear();
        trackCombo.getSelectionModel().clearSelection();
        raceDatePicker.setValue(LocalDate.now());
        raceTimeField.clear();
        rows.clear();
    }

    private String notBlankOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private void setStatus(String text) {
        if (statusLabel != null) statusLabel.setText(text == null ? "" : text);
    }

    private void warn(String msg) {
        var a = new Alert(Alert.AlertType.WARNING);
        a.setTitle("Add Race");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    public record RaceDTO(String raceName, String trackName, LocalDate raceDate, String raceTime) { }
    public record RaceResultDTO(String horseId, int position, BigDecimal prize) { }

    private static class HorseOptionStringConverter extends StringConverter<HorseOption> {
        @Override public String toString(HorseOption o) { return o == null ? "" : o.toString(); }
        @Override public HorseOption fromString(String s) { return null; }
    }
    private static class IntegerStringConverterSafe extends javafx.util.converter.IntegerStringConverter {
        @Override public Integer fromString(String v) { try { return super.fromString(v); } catch (Exception e) { return 1; } }
    }
    private static class BigDecimalStringConverterSafe extends StringConverter<BigDecimal> {
        @Override public String toString(BigDecimal o) { return o == null ? "" : o.toPlainString(); }
        @Override public BigDecimal fromString(String s) {
            if (s == null || s.isBlank()) return BigDecimal.ZERO;
            try { return new BigDecimal(s.trim()); } catch (Exception e) { return BigDecimal.ZERO; }
        }
    }
}

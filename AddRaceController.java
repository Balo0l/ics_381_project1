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

/**
 * Controller for add_race.fxml
 * - Top form creates a Race
 * - Bottom table captures RaceResults rows (horse, position, prize)
 * - Click "Save Race" to validate & collect data; pass to your AdminService
 */
public class AddRaceController implements Initializable {

    /* ===================== FXML fields (match add_race.fxml) ===================== */
    @FXML private TextField   raceNameField;
    @FXML private ComboBox<String> trackCombo;      // trackName
    @FXML private DatePicker raceDatePicker;
    @FXML private TextField  raceTimeField;         // "HH:mm" (store as VARCHAR or parse to LocalTime if you prefer)

    @FXML private TableView<RaceResultRow> resultsTable;
    @FXML private TableColumn<RaceResultRow, HorseOption> horseCol;
    @FXML private TableColumn<RaceResultRow, Integer>     positionCol;
    @FXML private TableColumn<RaceResultRow, BigDecimal>  prizeCol;

    @FXML private Label statusLabel;

    /* ===================== Data models for the table ===================== */

    /** A simple option for horses in the table's ComboBox column. */
    public static class HorseOption {
        private final int id;
        private final String name;

        public HorseOption(int id, String name) {
            this.id = id;
            this.name = name;
        }
        public int getId() { return id; }
        public String getName() { return name; }
        @Override public String toString() { return name + " (" + id + ")"; }
    }

    /** One editable row of the results table. */
    public static class RaceResultRow {
        private final ObjectProperty<HorseOption> horse = new SimpleObjectProperty<>();
        private final IntegerProperty position = new SimpleIntegerProperty(1);
        private final ObjectProperty<BigDecimal> prize = new SimpleObjectProperty<>(BigDecimal.ZERO);

        public RaceResultRow() { }
        public RaceResultRow(HorseOption horse, int position, BigDecimal prize) {
            this.horse.set(horse);
            this.position.set(position);
            this.prize.set(prize);
        }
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

    /* ===================== In-memory data (replace with DAO calls) ===================== */

    private final ObservableList<String> trackChoices = FXCollections.observableArrayList(
            // TODO: replace with TrackDao.findAll().map(Track::getTrackName)
            "King Abdulaziz Racetrack", "Riyadh Main Track", "Jeddah Sands"
    );

    private final ObservableList<HorseOption> horseChoices = FXCollections.observableArrayList(
            // TODO: replace with HorseDao.findAll().map(h -> new HorseOption(h.getHorseId(), h.getHorseName()))
            new HorseOption(1, "Desert Wind"),
            new HorseOption(2, "Night Falcon"),
            new HorseOption(3, "Golden Hoof")
    );

    private final ObservableList<RaceResultRow> rows = FXCollections.observableArrayList();

    /* ===================== Initialization ===================== */

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Seed combos
        trackCombo.setItems(trackChoices);
        raceDatePicker.setValue(LocalDate.now());

        // Table
        resultsTable.setItems(rows);
        resultsTable.setEditable(true);

        // Horse column: ComboBoxTableCell with HorseOption
        horseCol.setCellValueFactory(data -> data.getValue().horseProperty());
        horseCol.setCellFactory(col -> {
            ComboBoxTableCell<RaceResultRow, HorseOption> cell = new ComboBoxTableCell<>(new HorseOptionStringConverter(), horseChoices);
            return cell;
        });
        horseCol.setOnEditCommit(ev -> {
            RaceResultRow row = ev.getRowValue();
            row.setHorse(ev.getNewValue());
            resultsTable.refresh();
        });

        // Position column: editable integer with validation
        positionCol.setCellValueFactory(data -> data.getValue().positionProperty().asObject());
        positionCol.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverterSafe()));
        positionCol.setOnEditCommit(ev -> {
            int value = Math.max(1, ev.getNewValue() == null ? 1 : ev.getNewValue());
            ev.getRowValue().setPosition(value);
            resultsTable.refresh();
        });

        // Prize column: editable BigDecimal
        prizeCol.setCellValueFactory(data -> data.getValue().prizeProperty());
        prizeCol.setCellFactory(TextFieldTableCell.forTableColumn(new BigDecimalStringConverterSafe()));
        prizeCol.setOnEditCommit(ev -> {
            BigDecimal bd = ev.getNewValue() == null ? BigDecimal.ZERO : ev.getNewValue();
            if (bd.signum() < 0) bd = BigDecimal.ZERO;
            ev.getRowValue().setPrize(bd);
            resultsTable.refresh();
        });

        setStatus("Ready. Add result rows, fill the top form, then click Save Race.");
    }

    /* ===================== Button handlers (wired from FXML) ===================== */

    @FXML
    private void onAddResultRow() {
        rows.add(new RaceResultRow());
        setStatus("Added a result row.");
    }

    @FXML
    private void onRemoveSelectedRow() {
        RaceResultRow sel = resultsTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            rows.remove(sel);
            setStatus("Removed selected row.");
        } else {
            warn("Select a row to remove.");
        }
    }

    @FXML
    private void onSaveRace() {
        // 1) Validate top form
        String raceName = notBlankOrNull(raceNameField.getText());
        String trackName = trackCombo.getValue();
        LocalDate raceDate = raceDatePicker.getValue();
        String raceTime = notBlankOrNull(raceTimeField.getText()); // keep as string "HH:mm" per schema

        List<String> errors = new ArrayList<>();
        if (raceName == null) errors.add("Race Name is required.");
        if (trackName == null) errors.add("Track is required.");
        if (raceDate == null) errors.add("Race Date is required.");
        if (raceTime == null) errors.add("Race Time is required (HH:mm).");

        // 2) Validate rows
        if (rows.isEmpty()) errors.add("Add at least one race result row.");

        // Each row must have horse, position>=1, prize>=0
        for (int i = 0; i < rows.size(); i++) {
            RaceResultRow r = rows.get(i);
            if (r.getHorse() == null) errors.add("Row " + (i + 1) + ": select a horse.");
            if (r.getPosition() < 1) errors.add("Row " + (i + 1) + ": position must be >= 1.");
            if (r.getPrize() == null || r.getPrize().signum() < 0) errors.add("Row " + (i + 1) + ": prize must be >= 0.");
        }

        // Unique horses per race
        Set<Integer> uniqueHorseIds = new HashSet<>();
        for (RaceResultRow r : rows) {
            if (r.getHorse() != null) {
                if (!uniqueHorseIds.add(r.getHorse().getId())) {
                    errors.add("Each horse can appear only once. Duplicate: " + r.getHorse());
                }
            }
        }

        if (!errors.isEmpty()) {
            warn(String.join("\n", errors));
            return;
        }

        // 3) Build DTOs to pass to your service/DAO
        RaceDTO race = new RaceDTO(raceName, trackName, raceDate, raceTime);
        List<RaceResultDTO> results = rows.stream()
                .map(r -> new RaceResultDTO(r.getHorse().getId(), r.getPosition(), r.getPrize()))
                .collect(Collectors.toList());

        // 4) Call your service (uncomment when implemented)
        try {
            // Example expected service signature:
            // int newRaceId = AdminServiceHolder.get().addRaceWithResults(race, results);

            // For now, just simulate success:
            setStatus("Saved race \"" + race.raceName() + "\" with " + results.size() + " results.");
            clearForm();
        } catch (Exception ex) {
            warn("Failed to save race: " + ex.getMessage());
        }
    }

    /* ===================== Helpers ===================== */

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
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle("Add Race");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    /* ===================== DTOs you can pass to services ===================== */

    /** Minimal Race payload matching your schema (RaceName, TrackName, Date, Time). */
    public record RaceDTO(String raceName, String trackName, LocalDate raceDate, String raceTime) { }

    /** Minimal RaceResult payload (HorseId, finishing position, prize). */
    public record RaceResultDTO(int horseId, int position, BigDecimal prize) { }

    /* ===================== Converters ===================== */

    /** Converts HorseOption <-> String for the ComboBoxTableCell (shows name + id). */
    private static class HorseOptionStringConverter extends StringConverter<HorseOption> {
        @Override public String toString(HorseOption object) {
            return object == null ? "" : object.toString();
        }
        @Override public HorseOption fromString(String string) {
            // Not used (we select from list), return null to avoid accidental free text
            return null;
        }
    }

    /** Safe integer converter: defaults invalid input to 1. */
    private static class IntegerStringConverterSafe extends javafx.util.converter.IntegerStringConverter {
        @Override public Integer fromString(String value) {
            try {
                return super.fromString(value);
            } catch (Exception e) {
                return 1;
            }
        }
    }

    /** BigDecimal converter: treats blanks/invalids as 0.00 and strips non-numeric chars. */
    private static class BigDecimalStringConverterSafe extends StringConverter<BigDecimal> {
        @Override public String toString(BigDecimal object) {
            return object == null ? "" : object.toPlainString();
        }
        @Override public BigDecimal fromString(String string) {
            if (string == null) return BigDecimal.ZERO;
            String trimmed = string.trim();
            if (trimmed.isEmpty()) return BigDecimal.ZERO;
            try {
                // Allow simple inputs like "1000", "1000.50"
                return new BigDecimal(trimmed);
            } catch (Exception ex) {
                return BigDecimal.ZERO;
            }
        }
    }

    /* ===================== Optional: simple service locator ===================== */
    // If you want, create an AdminService and wire it here.
    // public interface AdminService {
    //     int addRaceWithResults(RaceDTO race, List<RaceResultDTO> results) throws Exception;
    // }
    // public static final class AdminServiceHolder {
    //     private static AdminService INSTANCE;
    //     public static void set(AdminService svc) { INSTANCE = svc; }
    //     public static AdminService get() { return Objects.requireNonNull(INSTANCE, "AdminService not set"); }
    // }
}

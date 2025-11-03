package org.example.horse_race_database_system;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class GuestDashboardController implements Initializable {

    @FXML private BorderPane root;             // fx:id="root"
    @FXML private Label statusLabel;           // fx:id="statusLabel"
    @FXML private Label dbStatusLabel;         // fx:id="dbStatusLabel"

    private static final String VIEW_BASE = "org/example/horse_race_database_system/";
    private static final String LOGIN_FXML = VIEW_BASE + "login.fxml";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (!Session.isGuest()) {
            warn("Access denied", "This area is for Guests only.");
            goToLogin();
            return;
        }
        setStatus("Ready.");
        setDbStatusConnected(true);
    }

    @FXML
    private void openBrowseHorsesByOwner() {
        loadIntoCenter(VIEW_BASE + "browse_horses_by_owner.fxml", "Browse Horses by Owner");
    }

    @FXML
    private void openWinningTrainers() {
        loadIntoCenter(VIEW_BASE + "winning_trainers.fxml", "Winning Trainers");
    }

    @FXML
    private void openTrainerWinnings() {
        loadIntoCenter(VIEW_BASE + "trainer_winnings.fxml", "Trainer Winnings");
    }

    @FXML
    private void openTrackStats() {
        loadIntoCenter(VIEW_BASE + "track_stats.fxml", "Track Stats");
    }

    @FXML
    private void logout() {
        Session.logout();
        goToLogin();
    }

    private void loadIntoCenter(String fileName, String humanName) {
        try {
            URL url = new File(fileName).toURI().toURL();
            Node content = FXMLLoader.load(url);
            root.setCenter(content);
            setStatus(humanName + " opened.");
        } catch (Exception ex) {
            setStatus("Failed to open: " + humanName);
            error("Unable to open " + humanName, ex.getMessage());
        }
    }

    private void goToLogin() {
        try {
            Stage stage = getStage();
            if (stage == null) {
                error("Navigation error", "Stage not available.");
                return;
            }
            URL url = new File(LOGIN_FXML).toURI().toURL();
            Parent view = FXMLLoader.load(url);
            stage.setScene(new Scene(view));
            stage.centerOnScreen();
        } catch (IOException e) {
            error("Navigation error", e.getMessage());
        }
    }

    private Stage getStage() {
        if (root != null && root.getScene() != null) {
            return (Stage) root.getScene().getWindow();
        }
        return null;
    }

    private void setStatus(String text) {
        if (statusLabel != null) statusLabel.setText(text == null ? "" : text);
    }

    private void setDbStatusConnected(boolean connected) {
        if (dbStatusLabel != null) {
            dbStatusLabel.setText(connected ? "DB: Connected" : "DB: Disconnected");
            dbStatusLabel.setStyle(connected ? "-fx-text-fill: #2e7d32;" : "-fx-text-fill: #c62828;");
        }
    }

    private void warn(String title, String message) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message == null ? "" : message);
        a.showAndWait();
    }

    private void error(String title, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message == null ? "" : message);
        a.showAndWait();
    }
}



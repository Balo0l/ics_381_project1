package org.example.horse_race_database_system;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class AdminDashboardController implements Initializable {

    @FXML private BorderPane root;             // fx:id="root" on the BorderPane
    @FXML private StackPane centerContent;     // fx:id="centerContent"
    @FXML private Label statusLabel;           // fx:id="statusLabel"
    @FXML private Label dbStatusLabel;         // fx:id="dbStatusLabel"

    // (Optional) if you later assign fx:id to the nav buttons, you can reference them:
    @FXML private Button addRaceBtn, deleteOwnerBtn, moveHorseBtn, approveTrainerBtn;

    private static final String VIEW_BASE = "org/example/horse_race_database_system/";
    private static final String ADD_RACE_FXML        = VIEW_BASE + "add_race.fxml";
    private static final String DELETE_OWNER_FXML    = VIEW_BASE + "delete_owner.fxml";
    private static final String MOVE_HORSE_FXML      = VIEW_BASE + "move_horse.fxml";
    private static final String APPROVE_TRAINER_FXML = VIEW_BASE + "approve_trainer.fxml";
    private static final String LOGIN_FXML           = VIEW_BASE + "login.fxml";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Access guard (expects you to be using the Session class we created earlier)
        if (!Session.isAdmin()) {
            warn("Access denied", "This area is for Admins only.");
            goToLogin();
            return;
        }

        // Initial UI state
        setStatus("Ready.");
        setDbStatusConnected(true); // change to false if you later detect a DB outage
    }

    /* ===================== Nav handlers (wired from FXML) ===================== */

    @FXML
    private void openAddRace() {
        loadIntoCenter(ADD_RACE_FXML, "Add Race + Results");
    }

    @FXML
    private void openDeleteOwner() {
        loadIntoCenter(DELETE_OWNER_FXML, "Delete Owner (Cascade)");
    }

    @FXML
    private void openMoveHorse() {
        loadIntoCenter(MOVE_HORSE_FXML, "Move Horse to Stable");
    }

    @FXML
    private void openApproveTrainer() {
        loadIntoCenter(APPROVE_TRAINER_FXML, "Approve Trainer to Stable");
    }

    @FXML
    private void logout() {
        Session.logout();
        goToLogin();
    }

    /* ============================= Helpers ============================= */

    private void loadIntoCenter(String fxmlPath, String humanName) {
        try {
            URL url = new File(fxmlPath).toURI().toURL();
            Node content = FXMLLoader.load(url);
            // Replace the center of the BorderPane (not just the StackPane placeholder)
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
        if (centerContent != null && centerContent.getScene() != null) {
            return (Stage) centerContent.getScene().getWindow();
        }
        return null;
    }

    private void setStatus(String text) {
        if (statusLabel != null) statusLabel.setText(text == null ? "" : text);
    }

    /** Call this later from a DB ping if you implement one */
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

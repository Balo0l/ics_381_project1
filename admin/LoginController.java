package org.example.horse_race_database_system;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;

public class LoginController {

    @FXML private Button adminBtn;  // fx:id="adminBtn"
    @FXML private Button guestBtn;  // fx:id="guestBtn"

    // Destination FXML files (filesystem relative paths)
    private static final String ADMIN_DASHBOARD_FXML = "org/example/horse_race_database_system/admin_dashboard.fxml";
    private static final String GUEST_DASHBOARD_FXML = "org/example/horse_race_database_system/guest_dashboard.fxml";

    @FXML
    private void onAdminClick() {
        Session.login(Session.Role.ADMIN);
        navigateTo(ADMIN_DASHBOARD_FXML);
    }

    @FXML
    private void onGuestClick() {
        Session.login(Session.Role.GUEST);
        navigateTo(GUEST_DASHBOARD_FXML);
    }


    private void navigateTo(String fxmlPath) {
        try {
            // Get the stage from either button (both are on the same scene)
            Stage stage = (Stage) (adminBtn != null ? adminBtn.getScene().getWindow() : guestBtn.getScene().getWindow());
            URL url = new File(fxmlPath).toURI().toURL();
            Parent root = FXMLLoader.load(url);
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (IOException | NullPointerException e) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Navigation Error");
            a.setHeaderText(null);
            a.setContentText("Could not open the next page:\n" + e.getMessage());
            a.showAndWait();
        }
    }
}

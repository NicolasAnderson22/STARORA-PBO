package controller;

import model.StaroraRewards;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.Parent;
import javafx.stage.Stage;
import view.ViewUtil;

public class MainWindowController {
    @FXML private Label lblWelcome;
    @FXML private Label lblAccount;

    public void setLoggedInMember(StaroraRewards member) {
        if (member == null) return;
        lblWelcome.setText("Halo, " + member.getNama());
        lblAccount.setText(member.getEmail() + "  •  " + member.getLevelType());
    }

    @FXML
    private void handleLogout() {
        try {
            Parent root = ViewUtil.loadFXML("login.fxml");
            Stage stage = (Stage) lblWelcome.getScene().getWindow();
            stage.setScene(new Scene(root, 960, 640));
            stage.setTitle("Starora Rewards Management System - Login");
            stage.setMinWidth(760);
            stage.setMinHeight(560);
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

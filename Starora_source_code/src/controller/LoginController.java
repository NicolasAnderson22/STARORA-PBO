package controller;

import database.MemberDAO;
import model.StaroraRewards;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import view.ViewUtil;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    private final MemberDAO memberDAO = new MemberDAO();

    @FXML
    public void initialize() {
        lblError.setText("");
    }

    @FXML
    private void handleLogin() {
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText();

        if (email.isEmpty() || password.isEmpty()) {
            lblError.setText("Email dan password wajib diisi.");
            return;
        }

        try {
            StaroraRewards loggedInMember = memberDAO.authenticate(email, password);
            if (loggedInMember == null) {
                lblError.setText("Email atau password tidak sesuai.");
                txtPassword.clear();
                return;
            }

            FXMLLoader loader = ViewUtil.createFXMLLoader("main_window.fxml");
            Parent root = loader.load();
            MainWindowController mainController = loader.getController();
            mainController.setLoggedInMember(loggedInMember);

            Stage stage = (Stage) txtEmail.getScene().getWindow();
            stage.setScene(new Scene(root, 1150, 680));
            stage.setTitle("Starora Rewards Management System");
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.centerOnScreen();
        } catch (SQLException e) {
            e.printStackTrace();
            lblError.setText("Tidak dapat terhubung ke database. Periksa PostgreSQL dan konfigurasi koneksi.");
        } catch (IOException e) {
            e.printStackTrace();
            lblError.setText("Halaman utama tidak dapat dibuka.");
        }
    }
}

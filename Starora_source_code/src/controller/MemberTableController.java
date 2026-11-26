package controller;

import database.MemberDAO;
import model.GoldLevel;
import model.GreenLevel;
import model.StaroraRewards;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;

public class MemberTableController {
    @FXML private TableView<StaroraRewards> memberTable;
    @FXML private TableColumn<StaroraRewards, Number> colId;
    @FXML private TableColumn<StaroraRewards, String> colNama;
    @FXML private TableColumn<StaroraRewards, String> colEmail;
    @FXML private TableColumn<StaroraRewards, String> colLevel;
    @FXML private TableColumn<StaroraRewards, Number> colStars;

    @FXML private TextField txtNama;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cbLevel;

    private final MemberDAO memberDAO = new MemberDAO();
    private StaroraRewards selectedMember;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cell -> cell.getValue().idProperty());
        colNama.setCellValueFactory(cell -> cell.getValue().namaProperty());
        colEmail.setCellValueFactory(cell -> cell.getValue().emailProperty());
        colLevel.setCellValueFactory(cell -> cell.getValue().levelTypeProperty());
        colStars.setCellValueFactory(cell -> cell.getValue().totalStarsProperty());

        cbLevel.getItems().addAll("GREEN", "GOLD");
        memberTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedMember = newVal;
                txtNama.setText(newVal.getNama());
                txtEmail.setText(newVal.getEmail());
                txtPassword.clear();
                txtPassword.setPromptText("Kosongkan jika tidak ingin mengubah password");
                cbLevel.setValue(newVal.getLevelType());
            }
        });
        loadData();
    }

    private void loadData() {
        memberTable.setItems(memberDAO.getAllMembers());
    }

    @FXML
    private void handleAddMember() {
        String nama = txtNama.getText() == null ? "" : txtNama.getText().trim();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText();
        String level = cbLevel.getValue();

        if (nama.isEmpty() || email.isEmpty() || password.isEmpty() || level == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Harap isi semua kolom form member!");
            return;
        }

        StaroraRewards newMember = createMember(0, nama, email, password, level, 0, LocalDate.now());
        if (!newMember.validate()) {
            showAlert(Alert.AlertType.WARNING, "Validasi Member", validationMessage(level));
            return;
        }

        if (memberDAO.insertMember(newMember)) {
            loadData();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Member berhasil ditambahkan!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Gagal", "Gagal menambahkan member. Periksa email (pastikan belum terdaftar) dan koneksi database.");
        }
    }

    @FXML
    private void handleUpdateMember() {
        if (selectedMember == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih member dari tabel terlebih dahulu!");
            return;
        }

        String nama = txtNama.getText() == null ? "" : txtNama.getText().trim();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText();
        String level = cbLevel.getValue();

        if (nama.isEmpty() || email.isEmpty() || level == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Harap isi nama, email, dan level member!");
            return;
        }

        if (password.isEmpty()) {
            password = selectedMember.getPassword();
        }

        StaroraRewards updatedMember = createMember(
            selectedMember.getId(), nama, email, password, level,
            selectedMember.getTotalStars(), selectedMember.getJoinDate()
        );

        if (selectedMember instanceof GoldLevel && updatedMember instanceof GoldLevel) {
            GoldLevel oldGold = (GoldLevel) selectedMember;
            GoldLevel newGold = (GoldLevel) updatedMember;
            newGold.setGoldVoucherCount(oldGold.getGoldVoucherCount());
            newGold.setGoldExpiryDate(oldGold.getGoldExpiryDate());
        } else if (selectedMember instanceof GreenLevel && updatedMember instanceof GreenLevel) {
            ((GreenLevel) updatedMember).setFreeDrinkEligible(((GreenLevel) selectedMember).isFreeDrinkEligible());
        }

        if (!updatedMember.validate()) {
            showAlert(Alert.AlertType.WARNING, "Validasi Member", validationMessage(level));
            return;
        }

        if (memberDAO.updateMember(updatedMember)) {
            loadData();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data member berhasil diperbarui!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Gagal", "Gagal memperbarui member. Pastikan email tidak digunakan member lain.");
        }
    }

    private StaroraRewards createMember(int id, String nama, String email, String password,
                                        String level, int stars, LocalDate joinDate) {
        if ("GOLD".equalsIgnoreCase(level)) {
            return new GoldLevel(id, nama, email, password, stars, joinDate, 1, joinDate.plusYears(1));
        }
        return new GreenLevel(id, nama, email, password, stars, joinDate, false);
    }

    private String validationMessage(String level) {
        int minLength = "GOLD".equalsIgnoreCase(level) ? 8 : 6;
        return "Email harus berformat benar dan password untuk level " + level +
               " minimal " + minLength + " karakter.";
    }

    @FXML
    private void handleDeleteMember() {
        if (selectedMember == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih member dari tabel terlebih dahulu!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(null);
        confirm.setContentText("Hapus member " + selectedMember.getNama() + "?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        if (memberDAO.deleteMember(selectedMember.getId())) {
            loadData();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Member berhasil dihapus!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Gagal", "Gagal menghapus member.");
        }
    }

    @FXML
    private void clearForm() {
        txtNama.clear();
        txtEmail.clear();
        txtPassword.clear();
        cbLevel.getSelectionModel().clearSelection();
        selectedMember = null;
        txtPassword.setPromptText("Password");
        memberTable.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

package controller;

import database.MenuDAO;
import model.Menu;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MenuTableController {
    @FXML private TableView<Menu> menuTable;
    @FXML private TableColumn<Menu, Number> colId;
    @FXML private TableColumn<Menu, String> colNama;
    @FXML private TableColumn<Menu, String> colKategori;
    @FXML private TableColumn<Menu, Number> colHarga;
    @FXML private TableColumn<Menu, Number> colStarCost;

    @FXML private TextField txtNamaItem;
    @FXML private TextField txtKategori;
    @FXML private TextField txtHarga;
    @FXML private TextField txtStarCost;

    private MenuDAO menuDAO = new MenuDAO();
    private Menu selectedMenu;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cell -> cell.getValue().idProperty());
        colNama.setCellValueFactory(cell -> cell.getValue().namaItemProperty());
        colKategori.setCellValueFactory(cell -> cell.getValue().kategoriProperty());
        colHarga.setCellValueFactory(cell -> cell.getValue().hargaProperty());
        colStarCost.setCellValueFactory(cell -> cell.getValue().starCostProperty());

        // Listener saat baris tabel diklik -> Otomatis mengisi form input
        menuTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedMenu = newVal;
                txtNamaItem.setText(newVal.getNamaItem());
                txtKategori.setText(newVal.getKategori());
                txtHarga.setText(String.valueOf(newVal.getHarga()));
                txtStarCost.setText(String.valueOf(newVal.getStarCost()));
            }
        });

        loadData();
    }

    private void loadData() {
        menuTable.setItems(menuDAO.getAllMenu());
    }

    @FXML
    private void handleAddMenu() {
        try {
            String nama = txtNamaItem.getText();
            String kategori = txtKategori.getText();
            if (nama.isEmpty() || kategori.isEmpty() || txtHarga.getText().isEmpty() || txtStarCost.getText().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Peringatan", "Semua kolom input menu wajib diisi!");
                return;
            }

            double harga = Double.parseDouble(txtHarga.getText());
            int starCost = Integer.parseInt(txtStarCost.getText());

            Menu menu = new Menu(0, nama, kategori, harga, starCost);
            if (menuDAO.insertMenu(menu)) {
                loadData();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Menu berhasil ditambahkan!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal", "Gagal menyimpan menu ke database.");
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Format Salah", "Harga dan Star Cost harus berupa angka!");
        }
    }

    @FXML
    private void handleUpdateMenu() {
        if (selectedMenu == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih baris menu dari tabel yang ingin di-update!");
            return;
        }

        try {
            selectedMenu.setNamaItem(txtNamaItem.getText());
            selectedMenu.setKategori(txtKategori.getText());
            selectedMenu.setHarga(Double.parseDouble(txtHarga.getText()));
            selectedMenu.setStarCost(Integer.parseInt(txtStarCost.getText()));

            if (menuDAO.updateMenu(selectedMenu)) {
                loadData();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Menu berhasil diperbarui!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Gagal", "Gagal memperbarui menu di database.");
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Format Salah", "Harga dan Star Cost harus berupa angka!");
        }
    }

    @FXML
    private void handleDeleteMenu() {
        if (selectedMenu == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih baris menu dari tabel yang ingin dihapus!");
            return;
        }

        if (menuDAO.deleteMenu(selectedMenu.getId())) {
            loadData();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Menu berhasil dihapus!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Gagal", "Gagal menghapus menu.");
        }
    }

    @FXML
    private void clearForm() {
        txtNamaItem.clear();
        txtKategori.clear();
        txtHarga.clear();
        txtStarCost.clear();
        selectedMenu = null;
        menuTable.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
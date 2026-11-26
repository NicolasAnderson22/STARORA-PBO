package controller;

import database.MemberDAO;
import database.MenuDAO;
import database.TransaksiDAO;
import model.Menu;
import model.StaroraRewards;
import model.Transaksi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.geometry.Insets;
import javafx.print.PrinterJob;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.time.format.DateTimeFormatter;

public class TransaksiTableController {
    @FXML private TableView<Transaksi> transaksiTable;
    @FXML private TableColumn<Transaksi, Number> colId;
    @FXML private TableColumn<Transaksi, String> colMember;
    @FXML private TableColumn<Transaksi, String> colMenu;
    @FXML private TableColumn<Transaksi, String> colWaktu;
    @FXML private TableColumn<Transaksi, Number> colJumlah;
    @FXML private TableColumn<Transaksi, Number> colTotal;
    @FXML private TableColumn<Transaksi, Number> colStars;

    @FXML private ComboBox<StaroraRewards> cbMember;
    @FXML private ComboBox<Menu> cbMenu;
    @FXML private TextField txtJumlah;
    @FXML private ListView<String> lvCart;
    @FXML private Label lblTotalKeranjang;

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final MemberDAO memberDAO = new MemberDAO();
    private final MenuDAO menuDAO = new MenuDAO();
    private final List<CartItem> cart = new ArrayList<>();
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    private static class CartItem {
        private final Menu menu;
        private int quantity;

        private CartItem(Menu menu, int quantity) {
            this.menu = menu;
            this.quantity = quantity;
        }
    }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cell -> cell.getValue().idProperty());
        colMember.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMember().getNama()));
        colMenu.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDaftarMenu()));
        colWaktu.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getTglTransaksi().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        ));
        colJumlah.setCellValueFactory(cell -> cell.getValue().jumlahProperty());
        colTotal.setCellValueFactory(cell -> cell.getValue().totalBayarProperty());
        colStars.setCellValueFactory(cell -> cell.getValue().starsEarnedProperty());

        setupComboBoxes();
        if (lvCart != null) {
            lvCart.setItems(FXCollections.observableArrayList());
            lvCart.setPlaceholder(new Label("Keranjang masih kosong."));
        }
        refreshCartDisplay();
        loadData();
    }

    private void setupComboBoxes() {
        if (cbMember == null || cbMenu == null) return;

        cbMember.setItems(memberDAO.getAllMembers());
        cbMember.setConverter(new StringConverter<StaroraRewards>() {
            @Override
            public String toString(StaroraRewards m) {
                return m == null ? "" : m.getNama() + " (" + m.getLevelType() + ")";
            }

            @Override
            public StaroraRewards fromString(String string) { return null; }
        });

        cbMenu.setItems(menuDAO.getAllMenu());
        cbMenu.setConverter(new StringConverter<Menu>() {
            @Override
            public String toString(Menu m) {
                return m == null ? "" : m.getNamaItem() + " - " + currencyFormat.format(m.getHarga());
            }

            @Override
            public Menu fromString(String string) { return null; }
        });
    }

    private void loadData() {
        transaksiTable.setItems(transaksiDAO.getAllTransaksi());
    }

    @FXML
    private void handleAddToCart() {
        if (cbMenu == null || txtJumlah == null || lvCart == null) return;

        Menu selectedMenu = cbMenu.getValue();
        String jumlahStr = txtJumlah.getText() == null ? "" : txtJumlah.getText().trim();
        if (selectedMenu == null || jumlahStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih menu dan isi jumlah produk terlebih dahulu!");
            return;
        }

        try {
            int quantity = Integer.parseInt(jumlahStr);
            if (quantity <= 0) {
                showAlert(Alert.AlertType.WARNING, "Peringatan", "Jumlah produk harus lebih dari 0!");
                return;
            }

            CartItem existingItem = cart.stream()
                    .filter(item -> item.menu.getId() == selectedMenu.getId())
                    .findFirst().orElse(null);
            if (existingItem == null) {
                cart.add(new CartItem(selectedMenu, quantity));
            } else {
                existingItem.quantity += quantity;
            }

            refreshCartDisplay();
            txtJumlah.clear();
            cbMenu.getSelectionModel().clearSelection();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Format Salah", "Jumlah produk harus berupa angka bulat!");
        }
    }

    @FXML
    private void handleRemoveCartItem() {
        if (lvCart == null) return;
        int selectedIndex = lvCart.getSelectionModel().getSelectedIndex();
        if (selectedIndex < 0 || selectedIndex >= cart.size()) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih produk di keranjang yang ingin dihapus!");
            return;
        }
        cart.remove(selectedIndex);
        refreshCartDisplay();
    }

    @FXML
    private void handleClearCart() {
        cart.clear();
        refreshCartDisplay();
    }

    private void refreshCartDisplay() {
        if (lvCart == null || lblTotalKeranjang == null) return;
        List<String> displayItems = new ArrayList<>();
        double total = 0;
        for (int i = 0; i < cart.size(); i++) {
            CartItem item = cart.get(i);
            double subtotal = item.menu.getHarga() * item.quantity;
            total += subtotal;
            displayItems.add((i + 1) + ". " + item.menu.getNamaItem()
                    + " x " + item.quantity + "  |  " + currencyFormat.format(subtotal));
        }
        lvCart.setItems(FXCollections.observableArrayList(displayItems));
        lblTotalKeranjang.setText("Total: " + currencyFormat.format(total));
    }

    @FXML
    private void handleCreateOrder() {
        if (cbMember == null || lvCart == null) return;

        StaroraRewards selectedMember = cbMember.getValue();
        if (selectedMember == null || cart.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih member dan tambahkan minimal satu produk ke keranjang!");
            return;
        }

        List<Menu> orderedMenus = new ArrayList<>();
        List<Integer> quantities = new ArrayList<>();
        double totalBayar = 0;
        for (CartItem item : cart) {
            orderedMenus.add(item.menu);
            quantities.add(item.quantity);
            totalBayar += item.menu.getHarga() * item.quantity;
        }
        int starsEarned = (int) (totalBayar / 10000);

        Transaksi transaksiBaru = transaksiDAO.insertTransaksi(
                selectedMember, orderedMenus, quantities, totalBayar, starsEarned);
        if (transaksiBaru != null) {
            loadData();
            setupComboBoxes();
            cart.clear();
            refreshCartDisplay();
            txtJumlah.clear();
            cbMember.getSelectionModel().clearSelection();
            cbMenu.getSelectionModel().clearSelection();
            showReceiptChoice(transaksiBaru);
        } else {
            showAlert(Alert.AlertType.ERROR, "Gagal", "Gagal menyimpan transaksi pesanan.");
        }
    }

    /** Menawarkan cetak struk segera setelah transaksi berhasil disimpan. */
    private void showReceiptChoice(Transaksi transaksi) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Transaksi Berhasil");
        alert.setHeaderText("Pesanan berhasil diproses.");
        alert.setContentText("Nomor Pesanan: #" + transaksi.getId()
                + "\nMember mendapat " + transaksi.getStarsEarned() + " Stars."
                + "\n\nApakah Anda ingin mencetak struk sekarang?");

        ButtonType printButton = new ButtonType("Cetak Struk", ButtonBar.ButtonData.YES);
        ButtonType doneButton = new ButtonType("Selesai", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(printButton, doneButton);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == printButton) {
            showReceiptPreview(transaksi);
        }
    }

    /** Mencetak ulang transaksi yang dipilih pada tabel riwayat. */
    @FXML
    private void handlePrintSelectedReceipt() {
        if (transaksiTable == null) return;
        Transaksi selected = transaksiTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan",
                    "Pilih transaksi pada tabel riwayat terlebih dahulu.");
            return;
        }
        showReceiptPreview(selected);
    }

    /** Menampilkan pratinjau struk sebelum dikirim ke printer. */
    private void showReceiptPreview(Transaksi transaksi) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Struk Pesanan");
        dialog.setHeaderText("Pratinjau Struk #" + transaksi.getId());
        if (transaksiTable != null && transaksiTable.getScene() != null) {
            dialog.initOwner(transaksiTable.getScene().getWindow());
        }

        ButtonType printButton = new ButtonType("Cetak Struk", ButtonBar.ButtonData.OK_DONE);
        ButtonType closeButton = new ButtonType("Tutup", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(printButton, closeButton);

        TextArea receiptArea = new TextArea(buildReceiptText(transaksi));
        receiptArea.setEditable(false);
        receiptArea.setWrapText(false);
        receiptArea.setFont(Font.font("Monospaced", 12));
        receiptArea.setPrefColumnCount(42);
        receiptArea.setPrefRowCount(25);
        receiptArea.setStyle("-fx-control-inner-background: white;");
        dialog.getDialogPane().setContent(receiptArea);
        dialog.getDialogPane().setPrefWidth(500);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == printButton) {
            printReceipt(transaksi);
        }
    }

    /** Membentuk isi struk berdasarkan data transaksi yang tersimpan. */
    private String buildReceiptText(Transaksi transaksi) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("==========================================\n")
                .append("             STARORA REWARDS\n")
                .append("              MANAGEMENT SYSTEM\n")
                .append("==========================================\n")
                .append("No. Pesanan : #").append(transaksi.getId()).append('\n')
                .append("Tanggal     : ")
                .append(transaksi.getTglTransaksi().format(
                        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")))
                .append("\n------------------------------------------\n")
                .append("MEMBER\n")
                .append("Nama        : ").append(transaksi.getMember().getNama()).append('\n')
                .append("Email       : ").append(transaksi.getMember().getEmail()).append('\n')
                .append("Level       : ").append(transaksi.getMember().getLevelType()).append('\n')
                .append("------------------------------------------\n")
                .append("DETAIL PESANAN\n");

        List<Menu> menus = transaksi.getMenus();
        List<Integer> quantities = transaksi.getQuantities();
        for (int i = 0; i < menus.size(); i++) {
            Menu menu = menus.get(i);
            int quantity = i < quantities.size() ? quantities.get(i) : 1;
            double subtotal = menu.getHarga() * quantity;
            receipt.append(menu.getNamaItem()).append('\n')
                    .append("  ").append(quantity).append(" x ")
                    .append(currencyFormat.format(menu.getHarga()))
                    .append(" = ").append(currencyFormat.format(subtotal)).append("\n");
        }

        receipt.append("------------------------------------------\n")
                .append("Total Qty   : ").append(transaksi.getJumlah()).append('\n')
                .append("Total Bayar : ").append(currencyFormat.format(transaksi.getTotalBayar())).append('\n')
                .append("Stars Earned: +").append(transaksi.getStarsEarned()).append(" Stars\n")
                .append("==========================================\n")
                .append("       Terima kasih telah berkunjung!\n")
                .append("             STARORA REWARDS\n")
                .append("==========================================\n");
        return receipt.toString();
    }

    /** Membuka dialog printer Windows/macOS/Linux melalui JavaFX PrinterJob. */
    private void printReceipt(Transaksi transaksi) {
        PrinterJob printerJob = PrinterJob.createPrinterJob();
        if (printerJob == null) {
            showAlert(Alert.AlertType.ERROR, "Printer Tidak Tersedia",
                    "Tidak ada printer yang dapat digunakan pada perangkat ini.");
            return;
        }

        boolean proceed = printerJob.showPrintDialog(
                transaksiTable != null && transaksiTable.getScene() != null
                        ? transaksiTable.getScene().getWindow() : null);
        if (!proceed) {
            printerJob.cancelJob();
            return;
        }

        Text receiptNode = new Text(buildReceiptText(transaksi));
        receiptNode.setFont(Font.font("Monospaced", 9));
        receiptNode.setWrappingWidth(275);
        VBox printableContent = new VBox(receiptNode);
        printableContent.setPadding(new Insets(12));
        printableContent.setStyle("-fx-background-color: white;");
        printableContent.setPrefWidth(300);

        boolean pagePrinted = printerJob.printPage(printableContent);
        if (pagePrinted && printerJob.endJob()) {
            showAlert(Alert.AlertType.INFORMATION, "Cetak Berhasil",
                    "Struk pesanan #" + transaksi.getId() + " berhasil dikirim ke printer.");
        } else {
            printerJob.cancelJob();
            showAlert(Alert.AlertType.ERROR, "Cetak Gagal",
                    "Struk tidak berhasil dicetak. Periksa koneksi dan pengaturan printer.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

package model;

import javafx.beans.property.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Transaksi {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StaroraRewards member;
    private final List<Menu> menus;
    private final List<Integer> quantities;
    private final ObjectProperty<LocalDateTime> tglTransaksi = new SimpleObjectProperty<>();
    private final IntegerProperty jumlah = new SimpleIntegerProperty();
    private final DoubleProperty totalBayar = new SimpleDoubleProperty();
    private final IntegerProperty starsEarned = new SimpleIntegerProperty();

    public Transaksi(int id, StaroraRewards member, List<Menu> menus, List<Integer> quantities,
                     LocalDateTime tglTransaksi, int jumlah, double totalBayar, int starsEarned) {
        setId(id);
        this.member = member;
        this.menus = Collections.unmodifiableList(new ArrayList<>(menus));
        this.quantities = Collections.unmodifiableList(new ArrayList<>(quantities));
        setTglTransaksi(tglTransaksi);
        setJumlah(jumlah);
        setTotalBayar(totalBayar);
        setStarsEarned(starsEarned);
    }

    public IntegerProperty idProperty() { return id; }
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }

    public StaroraRewards getMember() { return member; }

    // Dipertahankan untuk kompatibilitas: mengembalikan produk pertama pada pesanan.
    public Menu getMenu() { return menus.isEmpty() ? null : menus.get(0); }
    public List<Menu> getMenus() { return menus; }
    public List<Integer> getQuantities() { return quantities; }

    public String getDaftarMenu() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < menus.size(); i++) {
            if (i > 0) result.append(", ");
            result.append(menus.get(i).getNamaItem());
            if (i < quantities.size()) result.append(" x ").append(quantities.get(i));
        }
        return result.toString();
    }

    public ObjectProperty<LocalDateTime> tglTransaksiProperty() { return tglTransaksi; }
    public LocalDateTime getTglTransaksi() { return tglTransaksi.get(); }
    public void setTglTransaksi(LocalDateTime tgl) { this.tglTransaksi.set(tgl); }

    // Jumlah berisi total unit dari seluruh produk dalam satu pesanan.
    public IntegerProperty jumlahProperty() { return jumlah; }
    public int getJumlah() { return jumlah.get(); }
    public void setJumlah(int jumlah) { this.jumlah.set(jumlah); }

    public DoubleProperty totalBayarProperty() { return totalBayar; }
    public double getTotalBayar() { return totalBayar.get(); }
    public void setTotalBayar(double total) { this.totalBayar.set(total); }

    public IntegerProperty starsEarnedProperty() { return starsEarned; }
    public int getStarsEarned() { return starsEarned.get(); }
    public void setStarsEarned(int stars) { this.starsEarned.set(stars); }
}

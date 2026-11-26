package model;

import javafx.beans.property.*;

public class Menu {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty namaItem = new SimpleStringProperty();
    private final StringProperty kategori = new SimpleStringProperty();
    private final DoubleProperty harga = new SimpleDoubleProperty();
    private final IntegerProperty starCost = new SimpleIntegerProperty();

    public Menu(int id, String namaItem, String kategori, double harga, int starCost) {
        setId(id);
        setNamaItem(namaItem);
        setKategori(kategori);
        setHarga(harga);
        setStarCost(starCost);
    }

    public IntegerProperty idProperty() { return id; }
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }

    public StringProperty namaItemProperty() { return namaItem; }
    public String getNamaItem() { return namaItem.get(); }
    public void setNamaItem(String namaItem) { this.namaItem.set(namaItem); }

    public StringProperty kategoriProperty() { return kategori; }
    public String getKategori() { return kategori.get(); }
    public void setKategori(String kategori) { this.kategori.set(kategori); }

    public DoubleProperty hargaProperty() { return harga; }
    public double getHarga() { return harga.get(); }
    public void setHarga(double harga) { this.harga.set(harga); }

    public IntegerProperty starCostProperty() { return starCost; }
    public int getStarCost() { return starCost.get(); }
    public void setStarCost(int starCost) { this.starCost.set(starCost); }
}

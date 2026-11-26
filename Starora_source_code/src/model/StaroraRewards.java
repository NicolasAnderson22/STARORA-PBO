package model;

import javafx.beans.property.*;
import java.time.LocalDate;

public abstract class StaroraRewards implements Redeemable {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty nama = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final StringProperty password = new SimpleStringProperty();
    private final StringProperty levelType = new SimpleStringProperty();
    private final IntegerProperty totalStars = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> joinDate = new SimpleObjectProperty<>();

    public StaroraRewards(int id, String nama, String email, String password, String levelType, int totalStars, LocalDate joinDate) {
        setId(id);
        setNama(nama);
        setEmail(email);
        setPassword(password);
        setLevelType(levelType);
        setTotalStars(totalStars);
        setJoinDate(joinDate);
    }

    public abstract boolean validate();

    public IntegerProperty idProperty() { return id; }
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }

    public StringProperty namaProperty() { return nama; }
    public String getNama() { return nama.get(); }
    public void setNama(String nama) { this.nama.set(nama); }

    public StringProperty emailProperty() { return email; }
    public String getEmail() { return email.get(); }
    public void setEmail(String email) { this.email.set(email); }

    public StringProperty passwordProperty() { return password; }
    public String getPassword() { return password.get(); }
    public void setPassword(String password) { this.password.set(password); }

    public StringProperty levelTypeProperty() { return levelType; }
    public String getLevelType() { return levelType.get(); }
    public void setLevelType(String levelType) { this.levelType.set(levelType); }

    public IntegerProperty totalStarsProperty() { return totalStars; }
    public int getTotalStars() { return totalStars.get(); }
    public void setTotalStars(int totalStars) { this.totalStars.set(totalStars); }

    public ObjectProperty<LocalDate> joinDateProperty() { return joinDate; }
    public LocalDate getJoinDate() { return joinDate.get(); }
    public void setJoinDate(LocalDate joinDate) { this.joinDate.set(joinDate); }
}

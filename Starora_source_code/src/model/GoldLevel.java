package model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class GoldLevel extends StaroraRewards {
    private final IntegerProperty goldVoucherCount = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> goldExpiryDate = new SimpleObjectProperty<>();

    public GoldLevel(int id, String nama, String email, String password, int totalStars, LocalDate joinDate, int voucherCount, LocalDate expiryDate) {
        super(id, nama, email, password, "GOLD", totalStars, joinDate);
        setGoldVoucherCount(voucherCount);
        setGoldExpiryDate(expiryDate);
    }

    public IntegerProperty goldVoucherCountProperty() { return goldVoucherCount; }
    public int getGoldVoucherCount() { return goldVoucherCount.get(); }
    public void setGoldVoucherCount(int count) { this.goldVoucherCount.set(count); }

    public ObjectProperty<LocalDate> goldExpiryDateProperty() { return goldExpiryDate; }
    public LocalDate getGoldExpiryDate() { return goldExpiryDate.get(); }
    public void setGoldExpiryDate(LocalDate expiryDate) { this.goldExpiryDate.set(expiryDate); }

    @Override
    public boolean canRedeem(int starCost) {
        return getTotalStars() >= (starCost * 0.8) || getGoldVoucherCount() > 0;
    }

    @Override
    public void redeemReward(int starCost) {
        if (getGoldVoucherCount() > 0) {
            setGoldVoucherCount(getGoldVoucherCount() - 1);
        } else if (canRedeem(starCost)) {
            setTotalStars(getTotalStars() - (int)(starCost * 0.8));
        }
    }

    @Override
    public boolean validate() {
        return getEmail() != null && getEmail().contains("@") && getPassword() != null && getPassword().length() >= 8;
    }
}

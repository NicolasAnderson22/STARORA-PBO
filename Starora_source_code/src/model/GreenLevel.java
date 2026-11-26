package model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class GreenLevel extends StaroraRewards {
    private final BooleanProperty freeDrinkEligible = new SimpleBooleanProperty();

    public GreenLevel(int id, String nama, String email, String password, int totalStars, LocalDate joinDate, boolean freeDrinkEligible) {
        super(id, nama, email, password, "GREEN", totalStars, joinDate);
        setFreeDrinkEligible(freeDrinkEligible);
    }

    public BooleanProperty freeDrinkEligibleProperty() { return freeDrinkEligible; }
    public boolean isFreeDrinkEligible() { return freeDrinkEligible.get(); }
    public void setFreeDrinkEligible(boolean eligible) { this.freeDrinkEligible.set(eligible); }

    @Override
    public boolean canRedeem(int starCost) {
        return getTotalStars() >= starCost;
    }

    @Override
    public void redeemReward(int starCost) {
        if (canRedeem(starCost)) {
            setTotalStars(getTotalStars() - starCost);
        }
    }

    @Override
    public boolean validate() {
        return getEmail() != null && getEmail().contains("@") && getPassword() != null && getPassword().length() >= 6;
    }
}

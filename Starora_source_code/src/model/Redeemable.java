package model;

public interface Redeemable {
    boolean canRedeem(int starCost);
    void redeemReward(int starCost);
}

package model;

/**
 * Purpose: Membership plan tier with duration-based and loyalty discounts.
 */
public class Plan {
    private int planId;
    private String tier;
    private double fees;
    private int duration;

    public Plan(int planId, String tier, double fees, int duration) {
        this.planId = planId;
        this.tier = tier;
        this.fees = fees;
        this.duration = duration;
    }

    public double calculateDiscount(int months, boolean loyalMember) {
        double base = fees * months;
        double rate = 0.0;
        if (months >= 12) rate += 0.15;
        else if (months >= 6) rate += 0.10;
        else if (months >= 3) rate += 0.05;
        if (loyalMember) rate += 0.05;
        return base * rate;
    }

    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }
    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }
    public double getFees() { return fees; }
    public void setFees(double fees) { this.fees = fees; }
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    @Override
    public String toString() {
        return planId + " - " + tier + " (Rs." + fees + "/mo x " + duration + " mo)";
    }
}
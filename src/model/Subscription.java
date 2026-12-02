package model;

/**
 * Purpose: Tracks a member's active or expired subscription period.
 */
public class Subscription {
    private int subscriptionId;
    private String tier;
    private int startDate;
    private int endDate;
    private boolean status;

    public Subscription(int subscriptionId, String tier, int startDate, int endDate) {
        this.subscriptionId = subscriptionId;
        this.tier = tier;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = endDate >= startDate;
    }

    public Subscription() {
        this(0, "None", 0, 0);
        this.status = false;
    }

    public void updateSubscription(Plan plan, int currentDay) {
        this.tier = plan.getTier();
        int baseStart = (status && endDate >= currentDay) ? endDate : currentDay;
        if (!status || endDate < currentDay) {
            this.startDate = currentDay;
        }
        this.endDate = baseStart + (plan.getDuration() * 30);
        this.status = true;
    }

    public int calculateDaysRemaining(int currentDay) {
        if (!status || endDate < currentDay) return 0;
        return endDate - currentDay;
    }

    public void markExpired() {
        this.status = false;
    }

    public int getSubscriptionId() { return subscriptionId; }
    public void setSubscriptionId(int subscriptionId) { this.subscriptionId = subscriptionId; }
    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }
    public int getStartDate() { return startDate; }
    public int getEndDate() { return endDate; }
    public boolean getStatus() { return status; }
}
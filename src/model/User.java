package model;

/**
 * Purpose: Gym member extending Person with subscription and trainer assignment.
 */
public class User extends Person {
    private int loyaltyYears;
    private String password;
    private Subscription subscription;
    private String trainerId;

    public User(String id, String name, String phone, String email, int loyaltyYears, String password) {
        super(id, name, phone, email);
        this.loyaltyYears = loyaltyYears;
        this.password = password;
        this.subscription = new Subscription();
        this.trainerId = "Unassigned";
    }

    public User(String id, String name, String phone, String email, int loyaltyYears) {
        this(id, name, phone, email, loyaltyYears, "gym123");
    }

    @Override
    public String getRoleTitle() {
        return "Member (" + subscription.getTier() + ")";
    }

    @Override
    public boolean updateContact(String phone, String email) {
        boolean updated = super.updateContact(phone, email);
        if (updated) {
            System.out.println("   [Member Portal] Contact verified for " + name);
        }
        return updated;
    }

    public boolean registerUser() {
        return name != null && name.trim().length() >= 3
                && id != null && !id.trim().isEmpty()
                && email != null && email.contains("@");
    }

    public boolean hasActiveSubscription(int currentDay) {
        return subscription != null && subscription.getStatus() && subscription.getEndDate() >= currentDay;
    }

    public boolean isLoyalMember() {
        return loyaltyYears >= 2;
    }

    public int getLoyaltyYears() { return loyaltyYears; }
    public void setLoyaltyYears(int loyaltyYears) { this.loyaltyYears = loyaltyYears; }
    public String getPassword() { return password; }
    public Subscription getSubscription() { return subscription; }
    public void setSubscription(Subscription subscription) { this.subscription = subscription; }
    public String getTrainerId() { return trainerId; }
    public void setTrainerId(String trainerId) { this.trainerId = trainerId; }
}
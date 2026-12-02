package model;

/**
 * Purpose: Gym trainer extending Person with slot availability and client capacity tracking.
 */
public class Trainer extends Person {
    private String specialization;
    private int maxCapacity;
    private String[] availableSlots;
    private String[] assignedUserIds;
    private int assignedCount;

    public Trainer(String id, String name, String phone, String email,
                   String specialization, int maxCapacity, String[] availableSlots) {
        super(id, name, phone, email);
        this.specialization = specialization;
        this.maxCapacity = maxCapacity > 0 ? maxCapacity : 5;
        this.availableSlots = availableSlots != null ? availableSlots : new String[] { "Morning", "Evening" };
        this.assignedUserIds = new String[this.maxCapacity];
        this.assignedCount = 0;
    }

    public Trainer(String id, String name, String phone, String email, String specialization) {
        this(id, name, phone, email, specialization, 3, new String[] { "Morning", "Afternoon", "Evening" });
    }

    @Override
    public String getRoleTitle() {
        return "Trainer (" + specialization + ")";
    }

    @Override
    public boolean updateContact(String phone, String email) {
        boolean updated = super.updateContact(phone, email);
        if (updated) {
            System.out.println("   [Trainer Directory] Updated contact for Coach " + name);
        }
        return updated;
    }

    public boolean checkAvailability(String slot) {
        if (slot == null || assignedCount >= maxCapacity) return false;
        for (String s : availableSlots) {
            if (s != null && s.equalsIgnoreCase(slot.trim())) return true;
        }
        return false;
    }

    public boolean assignUser(String userId) {
        if (userId == null || assignedCount >= maxCapacity) return false;
        for (int i = 0; i < assignedCount; i++) {
            if (assignedUserIds[i].equalsIgnoreCase(userId)) return false;
        }
        assignedUserIds[assignedCount++] = userId;
        return true;
    }

    public String getSpecialization() { return specialization; }
    public int getMaxCapacity() { return maxCapacity; }
    public int getAssignedCount() { return assignedCount; }
    public String[] getAvailableSlots() { return availableSlots; }
}
package model;

/**
 * Purpose: Gym staff member extending Person.
 */
public class Staff extends Person {
    private Role role;
    private String shift;

    public Staff(String id, String name, String phone, String email, Role role, String shift) {
        super(id, name, phone, email);
        this.role = role;
        this.shift = shift;
    }

    @Override
    public String getRoleTitle() {
        return role != null ? "Staff (" + role.getRoleName() + ")" : "Staff";
    }

    @Override
    public boolean updateContact(String phone, String email) {
        boolean updated = super.updateContact(phone, email);
        System.out.println("   [Audit] Staff contact updated for " + id + ": " + updated);
        return updated;
    }

    public boolean canPerform(String permission) {
        return role != null && role.verifyPermission(permission);
    }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }
}
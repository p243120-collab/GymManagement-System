package model;

/**
 * Purpose: Abstract base class for all gym stakeholders (demonstrates inheritance & runtime polymorphism).
 */
public abstract class Person {
    protected String id;
    protected String name;
    protected String phone;
    protected String email;

    public Person(String id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public abstract String getRoleTitle();

    public boolean updateContact(String phone, String email) {
        if (phone != null && !phone.trim().isEmpty()) {
            this.phone = phone.trim();
        }
        if (email != null && email.contains("@")) {
            this.email = email.trim();
            return true;
        }
        return false;
    }

    public String getSummary() {
        return "[" + getRoleTitle() + "] " + id + " - " + name + " (" + phone + ", " + email + ")";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
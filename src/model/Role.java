package model;

/**
 * Purpose: Role-based permission checker for staff operations.
 */
public class Role {
    private int roleId;
    private String roleName;
    private String[] permissions;

    public Role(int roleId, String roleName, String[] permissions) {
        this.roleId = roleId;
        this.roleName = roleName;
        this.permissions = permissions != null ? permissions : new String[0];
    }

    public boolean verifyPermission(String permission) {
        if (permission == null) return false;
        for (String p : permissions) {
            if (p != null && p.equalsIgnoreCase(permission)) return true;
        }
        return false;
    }

    public int getRoleId() { return roleId; }
    public String getRoleName() { return roleName; }
    public String[] getPermissions() { return permissions; }
}
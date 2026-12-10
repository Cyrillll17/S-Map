package smap.model;

/** The account that is currently logged in. */
public class UserAccount {

    public enum Role { STUDENT, OFFICE_STAFF }

    private final String username;
    private final String displayName;
    private final Role role;

    public UserAccount(String username, String displayName, Role role) {
        this.username = username;
        this.displayName = displayName;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getDisplayName() { return displayName; }
    public Role getRole() { return role; }

    public boolean isStaff() {
        return role == Role.OFFICE_STAFF;
    }

    public String getRoleLabel() {
        return isStaff() ? "Office Staff" : "Student";
    }
}

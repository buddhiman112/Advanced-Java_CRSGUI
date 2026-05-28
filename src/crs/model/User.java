package crs.model;

import java.io.Serializable;


public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Unique username for login */
    private String username;

    /** Hashed/plain password for authentication */
    private String password;

    /** Full name of the user */
    private String fullName;

    /** User role: MANAGER, STAFF, VOLUNTEER */
    private String role;

    /**
     * Constructs a User with the given credentials and role.
     * @param username unique login identifier
     * @param password login password
     * @param fullName display name
     * @param role role of the user
     */
    public User(String username, String password, String fullName, String role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    // --- Getters and Setters ---

    /** @return the username */
    public String getUsername() { return username; }

    /** @param username new username to set */
    public void setUsername(String username) { this.username = username; }

    /** @return the password */
    public String getPassword() { return password; }

    /** @param password new password to set */
    public void setPassword(String password) { this.password = password; }

    /** @return the full name */
    public String getFullName() { return fullName; }

    /** @param fullName new full name to set */
    public void setFullName(String fullName) { this.fullName = fullName; }

    /** @return the role string */
    public String getRole() { return role; }

    /** @param role new role to set */
    public void setRole(String role) { this.role = role; }

    /**
     * Returns a string representation of the user.
     * @return formatted user info string
     */
    @Override
    public String toString() {
        return "[" + role + "] " + fullName + " (" + username + ")";
    }
}

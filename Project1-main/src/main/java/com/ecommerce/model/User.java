package com.ecommerce.model;

public class User {
    private int userId;
    private String username;
    private String passwordHash;
    private String role;

    // Constructor to easily create a new User
    public User(String username, String passwordHash, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    // Getters and Setters allow other files to read and update these variables
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    /**
     * Returns a clean display username for UI labels, stripping any email domain
     * if a legacy account stored an email address in the username column.
     */
    public String getDisplayUsername() {
        if (username == null || username.isBlank()) return "Customer";
        int at = username.indexOf('@');
        return at > 0 ? username.substring(0, at) : username;
    }
    
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
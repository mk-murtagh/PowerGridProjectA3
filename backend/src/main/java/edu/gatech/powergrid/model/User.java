package edu.gatech.powergrid.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity 
public class User {
    @Id 
    private int userId;

    private String username;
    private Role role;

    public User() {}
    
    public User(int userId, String username, Role role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }
}

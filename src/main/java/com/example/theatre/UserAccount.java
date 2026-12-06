package com.example.theatre;

import java.io.Serializable;

public class UserAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String username;
    private final String password;
    private final Role role;
    private boolean blocked;

    public UserAccount(String username, String password, Role role) {
        this.username = username; this.password = password; this.role = role; this.blocked = false;
    }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public boolean isBlocked() { return blocked; }
    public void setBlocked(boolean blocked) { this.blocked = blocked; }
}

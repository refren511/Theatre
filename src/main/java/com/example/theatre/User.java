package com.example.theatre;

public class User {

    private final String login;
    private final String password;
    private final String role;
    private boolean blocked;

    public User(String login, String password, String role, boolean blocked) {
        this.login = login;
        this.password = password;
        this.role = role;
        this.blocked = blocked;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    @Override
    public String toString() {
        return login + " (" + role + ")";
    }
}

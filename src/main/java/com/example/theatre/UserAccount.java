package com.example.theatre;

public class UserAccount {
    private final String username,password;
    private final Role role;
    private boolean blocked;
    public UserAccount(String username,String password,Role role){this.username=username;this.password=password;this.role=role;}
    public String getUsername(){return username;} public String getPassword(){return password;}
    public Role getRole(){return role;} public boolean isBlocked(){return blocked;}
    public void setBlocked(boolean blocked){this.blocked=blocked;}
}
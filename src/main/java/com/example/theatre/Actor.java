package com.example.theatre;

public class Actor {

    private int id;
    private String fullName;
    private int experience;
    private String mainRoles;

    public Actor(int id, String fullName, int experience, String mainRoles) {
        this.id = id;
        this.fullName = fullName;
        this.experience = experience;
        this.mainRoles = mainRoles;
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public int getExperience() {
        return experience;
    }

    public String getMainRoles() {
        return mainRoles;
    }

    public void update(String fullName, int experience, String mainRoles) {
        this.fullName = fullName;
        this.experience = experience;
        this.mainRoles = mainRoles;
    }
}

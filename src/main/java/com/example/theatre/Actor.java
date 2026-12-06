package com.example.theatre;

import java.io.Serializable;

public class Actor implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long id;
    private String fullName, experience, mainRoles;
    public Actor(long id,String fullName,String experience,String mainRoles){
        this.id=id;this.fullName=fullName;this.experience=experience;this.mainRoles=mainRoles;
    }
    public long getId(){return id;} public String getFullName(){return fullName;}
    public String getExperience(){return experience;} public String getMainRoles(){return mainRoles;}
    public void update(String name,String experience,String roles){this.fullName=name;this.experience=experience;this.mainRoles=roles;}
}

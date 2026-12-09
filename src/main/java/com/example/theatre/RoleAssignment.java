package com.example.theatre;

public class RoleAssignment {

    private int id;
    private int eventId;
    private int actorId;
    private String roleName;

    public RoleAssignment(int id, int eventId, int actorId, String roleName) {
        this.id = id;
        this.eventId = eventId;
        this.actorId = actorId;
        this.roleName = roleName;
    }

    public int getId() {
        return id;
    }

    public int getEventId() {
        return eventId;
    }

    public int getActorId() {
        return actorId;
    }

    public String getRoleName() {
        return roleName;
    }
}

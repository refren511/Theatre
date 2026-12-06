package com.example.theatre;

import java.io.Serializable;

public class RoleAssignment implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long eventId, actorId;
    private final String roleName;
    public RoleAssignment(long eventId,long actorId,String roleName){this.eventId=eventId;this.actorId=actorId;this.roleName=roleName;}
    public long getEventId(){return eventId;}
    public long getActorId(){return actorId;}
    public String getRoleName(){return roleName;}
}

package com.example.theatre;

import java.io.Serializable;

public class Ticket implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long id,eventId;
    private final String username,seat;
    private final double price;
    private boolean returned;
    public Ticket(long id,long eventId,String username,String seat,double price){
        this.id=id;this.eventId=eventId;this.username=username;this.seat=seat;this.price=price;this.returned=false;
    }
    public long getId(){return id;} public long getEventId(){return eventId;} public String getUsername(){return username;}
    public String getSeat(){return seat;} public double getPrice(){return price;} public boolean isReturned(){return returned;}
    public void setReturned(boolean returned){this.returned=returned;}
}

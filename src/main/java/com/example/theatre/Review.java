package com.example.theatre;

import java.io.Serializable;

public class Review implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long eventId;
    private final String username,text;
    private final int rating;
    public Review(long eventId,String username,int rating,String text){
        this.eventId=eventId;this.username=username;this.rating=rating;this.text=text;
    }
    public long getEventId(){return eventId;} public String getUsername(){return username;}
    public int getRating(){return rating;} public String getText(){return text;}
}

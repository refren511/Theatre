package com.example.theatre;

import java.io.Serializable;
import java.time.LocalDateTime;

public class TheatreEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long id;
    private String title, type, hall, director, description;
    private LocalDateTime dateTime;
    private String premiereDate;
    private int capacity;
    private double basePrice;

    public TheatreEvent(long id, String title, String type, LocalDateTime dateTime, String hall,
                        String director, String premiereDate, String description, int capacity, double basePrice) {
        this.id=id; this.title=title; this.type=type; this.dateTime=dateTime; this.hall=hall;
        this.director=director; this.premiereDate=premiereDate; this.description=description;
        this.capacity=capacity; this.basePrice=basePrice;
    }
    public long getId(){return id;} public String getTitle(){return title;} public String getType(){return type;}
    public LocalDateTime getDateTime(){return dateTime;} public String getHall(){return hall;}
    public String getDirector(){return director;} public String getPremiereDate(){return premiereDate;}
    public String getDescription(){return description;} public int getCapacity(){return capacity;}
    public double getBasePrice(){return basePrice;}
    public void update(String title,String type,LocalDateTime dateTime,String hall,String director,String premiereDate,
                       String description,int capacity,double basePrice){
        this.title=title;this.type=type;this.dateTime=dateTime;this.hall=hall;this.director=director;
        this.premiereDate=premiereDate;this.description=description;this.capacity=capacity;this.basePrice=basePrice;
    }
    @Override public String toString(){return title+" — "+dateTime;}
}

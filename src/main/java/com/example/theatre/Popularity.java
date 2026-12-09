package com.example.theatre;
public class Popularity {
    private String eventTitle; private int sold,capacity; private double occupancy,averageRating;
    public Popularity(String t,int s,int c,double o,double a){eventTitle=t;sold=s;capacity=c;occupancy=o;averageRating=a;}
    public String getEventTitle(){return eventTitle;} public int getSold(){return sold;} public int getCapacity(){return capacity;}
    public double getOccupancy(){return occupancy;} public double getAverageRating(){return averageRating;}
    public String getOccupancyText(){return String.format("%.1f%%",occupancy);} public String getRatingText(){return averageRating==0?"—":String.format("%.2f",averageRating);}
}
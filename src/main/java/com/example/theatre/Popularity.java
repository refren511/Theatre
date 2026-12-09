package com.example.theatre;

public class Popularity {

    private String eventTitle;
    private int sold;
    private int capacity;
    private double occupancy;
    private double averageRating;

    public Popularity(String eventTitle, int sold, int capacity,
                      double occupancy, double averageRating) {
        this.eventTitle = eventTitle;
        this.sold = sold;
        this.capacity = capacity;
        this.occupancy = occupancy;
        this.averageRating = averageRating;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public int getSold() {
        return sold;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getOccupancy() {
        return occupancy;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public String getOccupancyText() {
        return String.format("%.1f%%", occupancy);
    }

    public String getRatingText() {
        if (averageRating == 0) {
            return "—";
        }

        return String.format("%.2f", averageRating);
    }
}

package com.example.theatre;

public class Seat {

    private String id;
    private String hallId;
    private String category;
    private int row;
    private int number;

    public Seat(String id, String hallId, int row, int number, String category) {
        this.id = id;
        this.hallId = hallId;
        this.row = row;
        this.number = number;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public String getHallId() {
        return hallId;
    }

    public int getRow() {
        return row;
    }

    public int getNumber() {
        return number;
    }

    public String getCategory() {
        return category;
    }

    public String getLabel() {
        return "Ряд " + row + ", место " + number;
    }

    @Override
    public String toString() {
        return getLabel() + " — " + category;
    }
}

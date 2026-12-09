package com.example.theatre;

import java.time.LocalDate;

public class Review {

    private int id;
    private int eventId;
    private int rating;
    private String login;
    private String text;
    private LocalDate date;

    public Review(int id, int eventId, String login, int rating,
                  String text, LocalDate date) {
        this.id = id;
        this.eventId = eventId;
        this.login = login;
        this.rating = rating;
        this.text = text;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public int getEventId() {
        return eventId;
    }

    public String getLogin() {
        return login;
    }

    public int getRating() {
        return rating;
    }

    public String getText() {
        return text;
    }

    public LocalDate getDate() {
        return date;
    }
}

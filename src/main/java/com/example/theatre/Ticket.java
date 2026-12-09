package com.example.theatre;

import java.time.LocalDateTime;

public class Ticket {

    private int id;
    private int eventId;
    private String seatId;
    private String buyerLogin;
    private String status;
    private double price;
    private LocalDateTime purchaseDate;

    public Ticket(int id, int eventId, String seatId, String buyerLogin,
                  double price, String status, LocalDateTime purchaseDate) {
        this.id = id;
        this.eventId = eventId;
        this.seatId = seatId;
        this.buyerLogin = buyerLogin;
        this.price = price;
        this.status = status;
        this.purchaseDate = purchaseDate;
    }

    public int getId() {
        return id;
    }

    public int getEventId() {
        return eventId;
    }

    public String getSeatId() {
        return seatId;
    }

    public String getBuyerLogin() {
        return buyerLogin;
    }

    public double getPrice() {
        return price;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriceText() {
        return String.format("%.2f ₽", price);
    }
}

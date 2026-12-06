package com.example.theatre;

public enum Role {
    ADMIN("Администратор"), CASHIER("Кассир"), VIEWER("Зритель");
    private final String title;
    Role(String title) { this.title = title; }
    public String title() { return title; }
    @Override public String toString() { return title; }
}

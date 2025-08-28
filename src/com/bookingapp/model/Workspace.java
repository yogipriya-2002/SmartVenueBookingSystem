package com.bookingapp.model;

public class Workspace extends Venue {

    public Workspace(int id, String name, String location, double price, int capacity) {
        super(id, name, location, price, capacity);
    }

    @Override
    public double calculateFinalPrice(String date) {
        // Price is per-hour. Assume default 8-hour block if not otherwise specified.
        int hours = 8;
        return price * hours;
    }

    @Override
    public String getTypeLabel() {
        return "Workspace";
    }
}

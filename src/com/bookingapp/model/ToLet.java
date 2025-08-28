package com.bookingapp.model;

public class ToLet extends Venue {

    public ToLet(int id, String name, String location, double price, int capacity) {
        super(id, name, location, price, capacity);
    }

    @Override
    public double calculateFinalPrice(String date) {
        // Monthly rent as-is
        return price;
    }

    @Override
    public String getTypeLabel() {
        return "To-Let";
    }
}

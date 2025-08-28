package com.bookingapp.model;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.bookingapp.interfaces.Bookable;

public abstract class Venue implements Bookable {
    protected int id;
    protected String name;
    protected String location;
    protected double price;   // base price (per day / per hour / per month depending on subtype)
    protected int capacity;

    // For double-booking prevention at the venue level
    private final Set<String> bookedDates = new HashSet<>();

    protected Venue(int id, String name, String location, double price, int capacity) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.price = price;
        this.capacity = capacity;
    }

    // Each venue type computes final price using its own policy
    public abstract double calculateFinalPrice(String date);

    // ---- Bookable ----
    @Override
    public boolean book(String date) {
        // normalize date string to trim spaces
        String d = date == null ? "" : date.trim();
        if (d.isEmpty()) return false;
        if (bookedDates.contains(d)) return false;
        bookedDates.add(d);
        return true;
    }

    @Override
    public boolean cancelBooking(String date) {
        String d = date == null ? "" : date.trim();
        return bookedDates.remove(d);
    }

    public boolean isBooked(String date) {
        return bookedDates.contains(date == null ? "" : date.trim());
    }

    
    public int getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public double getPrice() { return price; }
    public int getCapacity() { return capacity; }

   
    @Override
    public String toString() {
        return String.format("%s | %s | ₹%,.2f | Capacity: %d",
                name, getTypeLabel(), price, capacity);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Venue)) return false;
        Venue v = (Venue) other;
        return this.id == v.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    
    public abstract String getTypeLabel();

    
    public String toCsv() {
        return String.join(",",
                Integer.toString(id),
                escape(name),
                escape(location),
                getTypeLabel(),
                Double.toString(price),
                Integer.toString(capacity)
        );
    }

    protected static String escape(String s) {
        if (s == null) return "";
        String x = s.replace("\"", "\"\"");
        return "\"" + x + "\"";
    }
}

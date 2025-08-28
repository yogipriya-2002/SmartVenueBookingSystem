package com.bookingapp.model;

public class Booking {
    private final int bookingId;
    private final Venue venue;
    private final User user;
    private String name;
    private double phone = 0;
    private final String date; // stored as string for simplicity (dd-MM-yyyy)
    private final double finalPrice;

    public Booking(int bookingId, Venue venue, User user, String date, double finalPrice) {
        this.bookingId = bookingId;
        this.venue = venue;
        this.user = user;
        this.name = name;
        this.phone = phone;
        this.date = date;
        this.finalPrice = finalPrice;
    }

    public int getBookingId() { return bookingId; }
    public Venue getVenue() { return venue; }
    public User getUser() { return user; }
    public String getDate() { return date; }
    public double getFinalPrice() { return finalPrice; }

    @Override
    public String toString() {
        return String.format(
            "Booking ID: BK%d\nVenue: %s\nDate: %s\nFinal Price: ₹%,.2f\nUser: %s (%s)",
            bookingId, venue.getName(), date, finalPrice, user.getName(), user.getEmail()
        );
    }

    public String toCsv() {
        // bookingId, venueId, userId, date, finalPrice
        return String.join(",",
            Integer.toString(bookingId),
            Integer.toString(venue.getId()),
            Integer.toString(user.getId()),
            escape(date),
            Double.toString(finalPrice)
        );
    }

    private static String escape(String s) {
        if (s == null) return "";
        String x = s.replace("\"", "\"\"");
        return "\"" + x + "\"";
    }
}

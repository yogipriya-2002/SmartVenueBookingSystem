package com.bookingapp.interfaces;

public interface Bookable {
    // Try to mark the date as booked for this venue.
    boolean book(String date);

    // Unmark a previously booked date for this venue.
    boolean cancelBooking(String date);
}

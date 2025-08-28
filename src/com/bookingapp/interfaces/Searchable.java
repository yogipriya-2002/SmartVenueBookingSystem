package com.bookingapp.interfaces;

import com.bookingapp.model.Venue;

public interface Searchable {
    // Returns a newly allocated array of matches (may be empty, never null)
    Venue[] search(Venue[] venues, int venueCount, String keyword);
}

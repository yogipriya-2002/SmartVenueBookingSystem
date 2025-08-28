package com.bookingapp.model;

import com.bookingapp.interfaces.Searchable;

public class User implements Searchable {
    private int id;
    private String name;
    private String email;

    public User(int id, String name, String email){
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId(){ return id; }
    public String getName(){ return name; }
    public String getEmail(){ return email; }

    // Simple String contains() based search across name/location/type
    @Override
    public Venue[] search(Venue[] venues, int venueCount, String keyword) {
        if (keyword == null) keyword = "";
        String key = keyword.trim().toLowerCase();

        // First pass: count matches
        int matchCount = 0;
        for (int i = 0; i < venueCount; i++) {
            Venue v = venues[i];
            if (matches(v, key)) matchCount++;
        }

        // Second pass: collect into a new array
        Venue[] results = new Venue[matchCount];
        int idx = 0;
        for (int i = 0; i < venueCount; i++) {
            Venue v = venues[i];
            if (matches(v, key)) results[idx++] = v;
        }
        return results;
    }

    private boolean matches(Venue v, String key) {
        return v.getName().toLowerCase().contains(key)
                || v.getLocation().toLowerCase().contains(key)
                || v.getTypeLabel().toLowerCase().contains(key);
    }

    // Convenience
    @Override
    public String toString() {
        return String.format("%s <%s>", name, email);
    }
}

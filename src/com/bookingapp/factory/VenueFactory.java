package com.bookingapp.factory;

import com.bookingapp.model.FunctionHall;
import com.bookingapp.model.ToLet;
import com.bookingapp.model.Venue;
import com.bookingapp.model.Workspace;

public class VenueFactory {

    public Venue createVenue(String type, int id, String name, String location, double price, int capacity) {
        String t = type == null ? "" : type.trim().toLowerCase();
        switch (t) {
            case "function hall":
            case "functionhall":
            case "hall":
                return new FunctionHall(id, name, location, price, capacity);
            case "workspace":
            case "co-work":
            case "cowork":
                return new Workspace(id, name, location, price, capacity);
            case "to-let":
            case "tolet":
            case "rental":
                return new ToLet(id, name, location, price, capacity);
            default:
                throw new IllegalArgumentException("Unknown venue type: " + type);
        }
    }
}

package com.bookingapp.model;

public class FunctionHall extends Venue {

    public FunctionHall(int id, String name, String location, double price, int capacity) {
        super(id, name, location, price, capacity);
    }

    @Override
    public double calculateFinalPrice(String date) {
        // Seasonal pricing: Sep–Dec +10%
        int month = extractMonth(date);
        double multiplier = (month >= 9 && month <= 12) ? 1.10 : 1.00;
        return price * multiplier;
    }

    @Override
    public String getTypeLabel() {
        return "Function Hall";
    }

    private int extractMonth(String date) {
        // Accepts dd-MM-yyyy or dd-MMM-yyyy etc. Best-effort: split by '-' and parse mid-token if numeric.
        if (date == null) return 0;
        String[] parts = date.split("-");
        if (parts.length < 2) return 0;
        try {
            return Integer.parseInt(parts[1]);
        } catch (NumberFormatException nfe) {
            return 0;
        }
    }
}

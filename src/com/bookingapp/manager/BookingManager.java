package com.bookingapp.manager;

import java.io.*;
import java.util.*;

import com.bookingapp.exceptions.AlreadyBookedException;
import com.bookingapp.model.Booking;
import com.bookingapp.model.User;
import com.bookingapp.model.Venue;

public class BookingManager {
    private static BookingManager INSTANCE;
    private final List<Booking> bookings = new ArrayList<>();
    private int nextBookingId = 100; // BK100, BK101, ...

    private BookingManager() {}
    
    

    public static synchronized BookingManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new BookingManager();
        }
        return INSTANCE;
    }

    public synchronized Booking addBooking(User user, Venue venue, String name, double phone, String date) throws AlreadyBookedException {
        if (venue.isBooked(date) || !venue.book(date)) {
            throw new AlreadyBookedException(venue.getName() + " is already booked for " + date + ".");
        }
        int id = ++nextBookingId;
        double finalPrice = venue.calculateFinalPrice(date);
        Booking booking = new Booking(id, venue, user, date, finalPrice);
        bookings.add(booking);
        return booking;
    }

    public synchronized boolean cancelBooking(int bookingId) {
        Iterator<Booking> it = bookings.iterator();
        while (it.hasNext()) {
            Booking b = it.next();
            if (b.getBookingId() == bookingId) {
                b.getVenue().cancelBooking(b.getDate());
                it.remove();
                return true;
            }
        }
        return false;
    }

    public synchronized Booking findById(int bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId() == bookingId) return b;
        }
        return null;
    }

    public synchronized List<Booking> getAll() {
        return new ArrayList<>(bookings);
    }

    // ---------------- File Persistence ----------------

    // Save bookings to CSV
    public synchronized void saveBookingsToFile(String filePath) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("bookingId,venueId,userId,date,finalPrice");
            for (Booking b : bookings) {
                pw.println(b.toCsv());
            }
        }
    }

    // Load bookings from CSV and re-mark venue dates as booked
    public synchronized void loadBookingsFromFile(
            String filePath,
            Map<Integer, Venue> venueIndex,
            Map<Integer, User> userIndex
    ) throws IOException {

        File f = new File(filePath);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String header = br.readLine(); // skip header
            String line;
            bookings.clear();
            int maxId = nextBookingId;

            while ((line = br.readLine()) != null) {
                String[] parts = splitCsv(line, 5);
                if (parts == null) continue;

                int bId = parseInt(parts[0], -1);
                int vId = parseInt(parts[1], -1);
                int uId = parseInt(parts[2], -1);
                String date = unquote(parts[3]);
                double price = parseDouble(parts[4], 0.0);

                Venue v = venueIndex.get(vId);
                User u = userIndex.get(uId);
                if (v == null || u == null) continue;

                // restore booked mark
                v.book(date);
                bookings.add(new Booking(bId, v, u, date, price));
                if (bId > maxId) maxId = bId;
            }
            nextBookingId = Math.max(nextBookingId, maxId);
        }
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    private static double parseDouble(String s, double def) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return def; }
    }

    // Very small CSV splitter (supports simple quoted fields)
    private static String[] splitCsv(String line, int expected) {
        List<String> out = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    sb.append('"'); i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                out.add(sb.toString()); sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        out.add(sb.toString());
        if (out.size() != expected) return null;
        return out.toArray(new String[0]);
    }

    private static String unquote(String s) {
        if (s == null) return "";
        String x = s.trim();
        if (x.startsWith("\"") && x.endsWith("\"") && x.length() >= 2) {
            x = x.substring(1, x.length() - 1).replace("\"\"", "\"");
        }
        return x;
    }
    
    
    
 // Save single booking as a receipt
    public synchronized void saveReceipt(Booking booking, String filePath) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath, true))) { // append mode
            pw.println("========== BOOKING RECEIPT ==========");
            pw.println("Booking ID: CQ" + booking.getBookingId());
            pw.println("User: " + booking.getUser().getName() + " (" + booking.getUser().getEmail() + ")");
            pw.println("Venue: " + booking.getVenue().getName() + " | " + booking.getVenue().getTypeLabel());
            pw.println("Date: " + booking.getDate());
            pw.printf("Final Price: ₹%,.2f%n", booking.getFinalPrice());
            pw.println("=====================================");
            pw.println();
        }
    }

}

package com.booking.main;

import com.bookingapp.exceptions.AlreadyBookedException;
import com.bookingapp.exceptions.VenueNotFoundException;
import com.bookingapp.factory.VenueFactory;
import com.bookingapp.manager.BookingManager;
import com.bookingapp.model.*;

import java.io.*;
import java.util.*;

public class Application {

    
    private static final int MAX_VENUES = 200;
    private static final Venue[] VENUES = new Venue[MAX_VENUES];
    private static int VENUE_COUNT = 0;

 
    private static final Map<Integer, Venue> VENUE_INDEX = new HashMap<>();
    private static final Map<Integer, User> USER_INDEX = new HashMap<>();

    // File paths
    private static final String VENUES_TXT = "venues.txt";
    private static final String BOOKINGS_TXT = "bookings.txt";

    public static void main(String[] args) {
        seedData();

        Scanner sc = new Scanner(System.in);
        User currentUser = new User(1, "Yoshi", "yoshi@example.com"); // sample user
        USER_INDEX.put(currentUser.getId(), currentUser);

        System.out.println("\n===*****=== SMART VENUE & WORKSPACE BOOKING SYSTEM ===*****===\n");

        boolean running = true;
        
        
        while (running) {
            printMenu();
            System.out.print("Choose an option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1": // List all venues
                    listAllVenues();
                    break;

                case "2": // Search
                    System.out.print("Enter keyword (location/type/name): ");
                    String kw = sc.nextLine();
                    Venue[] results = currentUser.search(VENUES, VENUE_COUNT, kw);
                    if (results.length == 0) {
                        System.out.println("No venues matched your search.\n");
                    } else {
                        System.out.println("[INFO] Search results:");
                        for (int i = 0; i < results.length; i++) {
                            Venue v = results[i];
                            System.out.printf("  %d) %s | %s | ₹%,.2f | Capacity: %d (ID=%d)%n",
                                    (i + 1), v.getName(), v.getTypeLabel(), v.getPrice(), v.getCapacity(), v.getId());
                        }
                        System.out.println();
                    }
                    break;

                case "3": // Book
                    try {
                        Venue v = promptVenueById(sc);
                        System.out.println("Enter Name: ");
                        String name = sc.nextLine().trim();
                        System.out.println("Enter Phone No: ");
                        double phone = sc.nextDouble();
                        sc.nextLine();
                        System.out.print("Enter date (dd-MM-yyyy): ");
                        String date = sc.nextLine().trim();

                        Booking b = BookingManager.getInstance().addBooking(currentUser, v, name,phone, date);
                        System.out.println("\n Your Booking is Success");
                        System.out.println("Booking ID: BK" + b.getBookingId());
                        System.out.println("Name: "+name);
                        System.out.println("Phone No: "+phone);
                        System.out.println("Venue: " + v.getName());
                        System.out.println("Date: " + date);
                        System.out.printf("Final Price: ₹%,.2f%n%n", b.getFinalPrice());
                    } catch (VenueNotFoundException e) {
                        System.out.println("Unavailable Venue..." + e.getMessage() + "\n");
                    } catch (AlreadyBookedException e) {
                        System.out.println("Sorry, It's already Booked: " + e.getMessage() + "\n");
                    }
                    break;

                case "4": // Cancel booking
                    System.out.print("Enter Booking ID (number only, e.g., 101): ");
                    String sId = sc.nextLine().trim();
                    int id = parseInt(sId, -1);
                    if (id < 0) {
                        System.out.println("Invalid booking id. --> Please enter a valid ID...\n");
                        break;
                    }
                    boolean ok = BookingManager.getInstance().cancelBooking(id);
                    if (ok) {
                        System.out.println("Booking BK" + id + " cancelled successfully.\n");
                    } else {
                        System.out.println("XXXXX Booking not found.\n");
                    }
                    break;

                case "5": // Save to files
                    try {
                        saveVenuesToFile(VENUES_TXT);
                        BookingManager.getInstance().saveBookingsToFile(BOOKINGS_TXT);
                        System.out.println("------> Data saved to files.\n");
                    } catch (IOException ioe) {
                        System.out.println("Failed to save files: " + ioe.getMessage() + "\n");
                    }
                    break;

                case "6": // Load from files
                    try {
                        loadVenuesFromFile(VENUES_TXT);
                        BookingManager.getInstance().loadBookingsFromFile(BOOKINGS_TXT, VENUE_INDEX, USER_INDEX);
                        System.out.println("Data loaded from files.\n");
                    } catch (IOException ioe) {
                        System.out.println(" Failed to load files: " + ioe.getMessage() + "\n");
                    }
                    break;

                case "7": // Show all bookings
                    List<Booking> all = BookingManager.getInstance().getAll();
                    if (all.isEmpty()) {
                        System.out.println(" No bookings yet.\n");
                    } else {
                        System.out.println("Current Bookings are :");
                        for (Booking b : all) {
                            System.out.println(b);
                            System.out.println("---------------------------------------");
                        }
                        System.out.println();
                    }
                    break;

                case "0":
                    running = false;
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("[INFO] Please choose a valid option.\n");
            }
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("1. Have a Look at the Venues/ Workspaces.....");
        System.out.println("2. Go and Search for a Venue");
        System.out.println("3. Book a Venue");
        System.out.println("4. To cancel a booking, choose 4");
        System.out.println("5. Save the Receipt");
        System.out.println("6. Load from Files");
        System.out.println("7. Display all the Bookings");
        System.out.println("0. Exit");
    }

    // ----- Helpers -----

    private static void listAllVenues() {
        System.out.println("[INFO] Available Venues:");
        for (int i = 0; i < VENUE_COUNT; i++) {
            Venue v = VENUES[i];
            System.out.printf("  %d) %s | %s | ₹%,.2f | Capacity: %d (ID=%d)%n",
                    (i + 1), v.getName(), v.getTypeLabel(), v.getPrice(), v.getCapacity(), v.getId());
        }
        System.out.println();
    }

    private static Venue promptVenueById(Scanner sc) throws VenueNotFoundException {
        System.out.print("Enter Venue ID: ");
        String text = sc.nextLine();
        int id = parseInt(text, -1);
        Venue v = VENUE_INDEX.get(id);
        if (v == null) {
            throw new VenueNotFoundException("Venue with ID " + id + " not found.");
        }
        return v;
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    // ----- Seed & File I/O for venues -----

    private static void seedData() {
        // Add three sample venues (as per sample)
        VenueFactory factory = new VenueFactory();
        addVenue(factory.createVenue("Function Hall", 1, "Golden Hive", "Hyderabad", 50000, 500));
        addVenue(factory.createVenue("Workspace", 2, "Hustle Hub", "Bangalore", 500, 20));
        addVenue(factory.createVenue("To-Let", 3, "TechPark Office", "Chennai", 100000, 50));
        addVenue(factory.createVenue("Function Hall", 4, "Grand Heaven", "Mysore", 75000, 600));
        addVenue(factory.createVenue("Workspace", 5, "On-Duty Space", "Mumbai", 1000, 30));
      
    }

    private static void addVenue(Venue v) {
        if (VENUE_COUNT >= MAX_VENUES) {
            throw new IllegalStateException("Venue storage full");
        }
        VENUES[VENUE_COUNT++] = v;
        VENUE_INDEX.put(v.getId(), v);
    }

    private static void saveVenuesToFile(String filePath) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("id,name,location,type,price,capacity");
            for (int i = 0; i < VENUE_COUNT; i++) {
                pw.println(VENUES[i].toCsv());
            }
        }
    }

    private static void loadVenuesFromFile(String filePath) throws IOException {
        File f = new File(filePath);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String header = br.readLine(); // skip header
            String line;

            // Reset current venues
            VENUE_COUNT = 0;
            VENUE_INDEX.clear();

            while ((line = br.readLine()) != null) {
                String[] parts = splitCsv(line, 6);
                if (parts == null) continue;

                int id = parseInt(parts[0], -1);
                String name = unquote(parts[1]);
                String location = unquote(parts[2]);
                String type = unquote(parts[3]);
                double price = parseDouble(parts[4], 0.0);
                int capacity = parseInt(parts[5], 0);

                Venue v = new com.bookingapp.factory.VenueFactory()
                        .createVenue(type, id, name, location, price, capacity);
                addVenue(v);
            }
        }
    }

    private static double parseDouble(String s, double def) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return def; }
    }

    // Small CSV helpers (supporting simple quotes)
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
    
    
    
}

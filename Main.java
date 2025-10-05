import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        System.out.println("=== CodeAlpha Hotel Reservation System ===");
        Hotel hotel = new Hotel();
        hotel.setRooms(Persistence.loadRooms());
        hotel.setReservations(Persistence.loadReservations());

        boolean running = true;
        while (running) {
            showMenu();
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": viewAllRooms(hotel); break;
                case "2": searchAndBook(hotel); break;
                case "3": cancelBooking(hotel); break;
                case "4": viewReservations(hotel); break;
                case "5": Persistence.saveRooms(hotel.getRooms()); Persistence.saveReservations(hotel.getReservations()); System.out.println("Saved data."); break;
                case "0": Persistence.saveRooms(hotel.getRooms()); Persistence.saveReservations(hotel.getReservations()); System.out.println("Goodbye!"); running = false; break;
                default: System.out.println("Invalid option."); 
            }
        }
        sc.close();
    }

    private static void showMenu() {
        System.out.println("\nMenu:");
        System.out.println("1) View all rooms");
        System.out.println("2) Search & Book room");
        System.out.println("3) Cancel reservation");
        System.out.println("4) View all reservations");
        System.out.println("5) Save data to disk");
        System.out.println("0) Exit");
        System.out.print("Choose> ");
    }

    private static void viewAllRooms(Hotel hotel) {
        System.out.println("Rooms:");
        for (Room r : hotel.getRooms()) {
            System.out.println(r);
        }
    }

    private static void searchAndBook(Hotel hotel) {
        System.out.print("Enter category (Standard/Deluxe/Suite): ");
        String category = sc.nextLine().trim();
        LocalDate checkIn = readDate("Check-in date (yyyy-MM-dd): ");
        LocalDate checkOut = readDate("Check-out date (yyyy-MM-dd): ");
        if (!checkOut.isAfter(checkIn)) {
            System.out.println("Check-out must be after check-in.");
            return;
        }
        List<Room> avail = hotel.searchAvailable(category, checkIn, checkOut);
        if (avail.isEmpty()) {
            System.out.println("No rooms available for selected category & dates.");
            return;
        }
        System.out.println("Available rooms:");
        for (Room r : avail) System.out.println(r);
        System.out.print("Enter Room ID to book: ");
        String roomId = sc.nextLine().trim();
        Room chosen = avail.stream().filter(r -> r.getId().equalsIgnoreCase(roomId)).findFirst().orElse(null);
        if (chosen == null) { System.out.println("Invalid room id or not available."); return; }
        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        double total = nights * chosen.getPricePerNight();
        System.out.println("Booking " + chosen.getId() + " for " + nights + " nights. Total: ₹" + String.format("%.2f", total));
        boolean paid = PaymentSimulator.processPayment(total);
        if (!paid) {
            System.out.println("Payment failed - booking not completed.");
            return;
        }
        Reservation res = hotel.bookRoom("Guest", roomId, checkIn, checkOut);
        if (res == null) {
            System.out.println("Booking failed (room became unavailable).");
            return;
        }
        Persistence.saveReservations(hotel.getReservations());
        System.out.println("Booking successful!");
        System.out.println(res);
    }

    private static void cancelBooking(Hotel hotel) {
        System.out.print("Enter Reservation ID to cancel: ");
        String id = sc.nextLine().trim();
        Reservation r = hotel.findReservation(id);
        if (r == null) { System.out.println("Reservation not found."); return; }
        if (!r.getStatus().equals("ACTIVE")) { System.out.println("Reservation is already cancelled."); return; }
        System.out.print("Confirm cancel (yes/no): ");
        String y = sc.nextLine().trim();
        if (!y.equalsIgnoreCase("yes")) { System.out.println("Cancellation aborted."); return; }
        boolean ok = hotel.cancelReservation(id);
        if (ok) {
            Persistence.saveReservations(hotel.getReservations());
            System.out.println("Reservation cancelled. Refund simulated (no real transfer).");
        } else {
            System.out.println("Cancellation failed.");
        }
    }

    private static void viewReservations(Hotel hotel) {
        System.out.println("Reservations:");
        for (Reservation r : hotel.getReservations()) {
            System.out.println(r);
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String s = sc.nextLine().trim();
                return LocalDate.parse(s, F);
            } catch (Exception e) {
                System.out.println("Invalid date format. Use yyyy-MM-dd.");
            }
        }
    }
}

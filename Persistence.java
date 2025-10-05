import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.time.LocalDate;

public class Persistence {
    private static final String DATA_DIR = "data";
    private static final String ROOMS_FILE = DATA_DIR + "/rooms.csv";
    private static final String RES_FILE = DATA_DIR + "/reservations.csv";

    // Ensure data dir exists
    private static void ensure() {
        try { Files.createDirectories(Paths.get(DATA_DIR)); } catch (IOException e) { System.err.println("Could not create data dir: " + e.getMessage()); }
    }

    // Rooms
    public static List<Room> loadRooms() {
        ensure();
        List<Room> list = new ArrayList<>();
        Path p = Paths.get(ROOMS_FILE);
        if (Files.exists(p)) {
            try (BufferedReader br = Files.newBufferedReader(p)) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    Room r = Room.fromCSV(line);
                    if (r != null) list.add(r);
                }
            } catch (IOException e) { System.err.println("Error reading rooms: " + e.getMessage()); }
        } else {
            // create sample rooms
            list.add(new Room("R101","Standard",2500));
            list.add(new Room("R102","Standard",2500));
            list.add(new Room("R201","Deluxe",4500));
            list.add(new Room("R202","Deluxe",4700));
            list.add(new Room("R301","Suite",8000));
            list.add(new Room("R302","Suite",8500));
            saveRooms(list);
        }
        return list;
    }

    public static void saveRooms(List<Room> rooms) {
        ensure();
        try (PrintWriter pw = new PrintWriter(new FileWriter(ROOMS_FILE))) {
            for (Room r : rooms) pw.println(r.toCSV());
        } catch (IOException e) { System.err.println("Error saving rooms: " + e.getMessage()); }
    }

    // Reservations
    public static List<Reservation> loadReservations() {
        ensure();
        List<Reservation> list = new ArrayList<>();
        Path p = Paths.get(RES_FILE);
        if (Files.exists(p)) {
            try (BufferedReader br = Files.newBufferedReader(p)) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    Reservation r = Reservation.fromCSV(line);
                    if (r != null) list.add(r);
                }
            } catch (IOException e) { System.err.println("Error reading reservations: " + e.getMessage()); }
        }
        return list;
    }

    public static void saveReservations(List<Reservation> reservations) {
        ensure();
        try (PrintWriter pw = new PrintWriter(new FileWriter(RES_FILE))) {
            for (Reservation r : reservations) pw.println(r.toCSV());
        } catch (IOException e) { System.err.println("Error saving reservations: " + e.getMessage()); }
    }
}

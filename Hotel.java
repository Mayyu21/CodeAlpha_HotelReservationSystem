import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class Hotel {
    private List<Room> rooms = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();

    public Hotel() {
        // empty; rooms will be loaded by Persistence or we can initialize sample rooms
    }

    public void setRooms(List<Room> r) { rooms = r; }
    public void setReservations(List<Reservation> r) { reservations = r; }

    public List<Room> getRooms() { return rooms; }
    public List<Reservation> getReservations() { return reservations; }

    public void addRoom(Room r) { rooms.add(r); }

    // Return list of available rooms for category and date range
    public List<Room> searchAvailable(String category, LocalDate checkIn, LocalDate checkOut) {
        List<String> bookedRoomIds = reservations.stream()
            .filter(res -> res.getStatus().equals("ACTIVE"))
            .filter(res -> datesOverlap(res.getCheckIn(), res.getCheckOut(), checkIn, checkOut))
            .map(Reservation::getRoomId)
            .collect(Collectors.toList());

        return rooms.stream()
            .filter(r -> r.getCategory().equalsIgnoreCase(category))
            .filter(r -> !bookedRoomIds.contains(r.getId()))
            .collect(Collectors.toList());
    }

    // helper overlap: returns true if intervals overlap (inclusive of checkIn, exclusive of checkOut)
    private boolean datesOverlap(LocalDate aStart, LocalDate aEnd, LocalDate bStart, LocalDate bEnd) {
        // overlap if not (aEnd <= bStart || bEnd <= aStart)
        return !(aEnd.isEqual(bStart) || aEnd.isBefore(bStart) || bEnd.isEqual(aStart) || bEnd.isBefore(aStart));
    }

    public Reservation bookRoom(String customerName, String roomId, LocalDate checkIn, LocalDate checkOut) {
        Room room = rooms.stream().filter(r -> r.getId().equalsIgnoreCase(roomId)).findFirst().orElse(null);
        if (room == null) return null;
        // check availability
        List<Room> avail = searchAvailable(room.getCategory(), checkIn, checkOut);
        boolean ok = avail.stream().anyMatch(r -> r.getId().equalsIgnoreCase(roomId));
        if (!ok) return null;
        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights <= 0) return null;
        double total = nights * room.getPricePerNight();
        Reservation res = new Reservation(customerName, roomId, room.getCategory(), checkIn, checkOut, total);
        reservations.add(res);
        return res;
    }

    public boolean cancelReservation(String reservationId) {
        for (Reservation r : reservations) {
            if (r.getReservationId().equals(reservationId) && r.getStatus().equals("ACTIVE")) {
                r.cancel();
                return true;
            }
        }
        return false;
    }

    public Reservation findReservation(String reservationId) {
        return reservations.stream().filter(r -> r.getReservationId().equals(reservationId)).findFirst().orElse(null);
    }
}

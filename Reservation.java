import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Reservation {
    private String reservationId;
    private String customerName;
    private String roomId;
    private String category;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double totalPrice;
    private String status; // ACTIVE or CANCELLED
    private String timestamp;

    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Reservation(String customerName, String roomId, String category,
                       LocalDate checkIn, LocalDate checkOut, double totalPrice) {
        this.reservationId = UUID.randomUUID().toString().substring(0,8);
        this.customerName = customerName;
        this.roomId = roomId;
        this.category = category;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalPrice = totalPrice;
        this.status = "ACTIVE";
        this.timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // Constructor for loading from CSV (keeps original ID & timestamp)
    public Reservation(String reservationId, String customerName, String roomId, String category,
                       LocalDate checkIn, LocalDate checkOut, double totalPrice, String status, String timestamp) {
        this.reservationId = reservationId;
        this.customerName = customerName;
        this.roomId = roomId;
        this.category = category;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalPrice = totalPrice;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getReservationId() { return reservationId; }
    public String getCustomerName() { return customerName; }
    public String getRoomId() { return roomId; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
    public void cancel() { status = "CANCELLED"; }

    public String toCSV() {
        return String.join(",",
            reservationId,
            customerName,
            roomId,
            category,
            checkIn.format(F),
            checkOut.format(F),
            String.format("%.2f", totalPrice),
            status,
            timestamp
        );
    }

    public static Reservation fromCSV(String line) {
        String[] p = line.split(",", -1);
        if (p.length < 9) return null;
        return new Reservation(
            p[0],
            p[1],
            p[2],
            p[3],
            LocalDate.parse(p[4], F),
            LocalDate.parse(p[5], F),
            Double.parseDouble(p[6]),
            p[7],
            p[8]
        );
    }

    @Override
    public String toString() {
        return String.format("ResID:%s | %s | Room:%s (%s) | %s -> %s | ₹%.2f | %s",
            reservationId, customerName, roomId, category, checkIn.format(F), checkOut.format(F), totalPrice, status);
    }
}

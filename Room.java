public class Room {
    private String id;
    private String category; // Standard, Deluxe, Suite
    private double pricePerNight;

    public Room(String id, String category, double pricePerNight) {
        this.id = id;
        this.category = category;
        this.pricePerNight = pricePerNight;
    }

    public String getId() { return id; }
    public String getCategory() { return category; }
    public double getPricePerNight() { return pricePerNight; }

    public String toCSV() {
        return String.format("%s,%s,%.2f", id, category, pricePerNight);
    }

    public static Room fromCSV(String line) {
        String[] p = line.split(",");
        if (p.length < 3) return null;
        return new Room(p[0], p[1], Double.parseDouble(p[2]));
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-8s | ₹%7.2f", id, category, pricePerNight);
    }
}

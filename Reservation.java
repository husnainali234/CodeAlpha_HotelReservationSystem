/**
 * Represents a booking made by a guest for a specific room and
 * number of nights, including simulated payment status.
 */
public class Reservation {

    private final String reservationId;
    private final String guestName;
    private final int roomNumber;
    private final Room.Category category;
    private final int nights;
    private final double totalCost;
    private boolean paid;

    public Reservation(String reservationId, String guestName, int roomNumber,
                        Room.Category category, int nights, double totalCost) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.category = category;
        this.nights = nights;
        this.totalCost = totalCost;
        this.paid = false;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getGuestName() {
        return guestName;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public Room.Category getCategory() {
        return category;
    }

    public int getNights() {
        return nights;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public boolean isPaid() {
        return paid;
    }

    public void markPaid() {
        this.paid = true;
    }

    public String toCsv() {
        return String.join(",", reservationId, guestName, String.valueOf(roomNumber),
                category.name(), String.valueOf(nights), String.valueOf(totalCost), String.valueOf(paid));
    }

    public static Reservation fromCsv(String line) {
        String[] p = line.split(",");
        Reservation r = new Reservation(p[0], p[1], Integer.parseInt(p[2]),
                Room.Category.valueOf(p[3]), Integer.parseInt(p[4]), Double.parseDouble(p[5]));
        if (Boolean.parseBoolean(p[6])) {
            r.markPaid();
        }
        return r;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-15s Room %-4d %-10s %2d night(s)  $%-8.2f  %s",
                reservationId, guestName, roomNumber, category, nights, totalCost,
                paid ? "PAID" : "UNPAID");
    }
}

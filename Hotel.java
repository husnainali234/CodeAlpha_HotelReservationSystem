import java.util.ArrayList;
import java.util.List;

/**
 * Central class that manages the hotel's rooms and reservations:
 * searching for available rooms, booking, cancelling, and simulating
 * payment.
 */
public class Hotel {

    private final List<Room> rooms;
    private final List<Reservation> reservations;
    private int nextReservationNumber;

    public Hotel() {
        rooms = new ArrayList<>();
        reservations = new ArrayList<>();
        nextReservationNumber = 1;
        seedRooms();
    }

    private void seedRooms() {
        int roomNumber = 101;
        for (int i = 0; i < 5; i++) rooms.add(new Room(roomNumber++, Room.Category.STANDARD));
        roomNumber = 201;
        for (int i = 0; i < 4; i++) rooms.add(new Room(roomNumber++, Room.Category.DELUXE));
        roomNumber = 301;
        for (int i = 0; i < 3; i++) rooms.add(new Room(roomNumber++, Room.Category.SUITE));
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public List<Room> searchAvailableRooms(Room.Category category) {
        List<Room> available = new ArrayList<>();
        for (Room r : rooms) {
            if (!r.isBooked() && (category == null || r.getCategory() == category)) {
                available.add(r);
            }
        }
        return available;
    }

    public Room findRoom(int roomNumber) {
        for (Room r : rooms) {
            if (r.getRoomNumber() == roomNumber) {
                return r;
            }
        }
        return null;
    }

    /** Books a room for a guest and returns the created reservation, or null if unavailable. */
    public Reservation bookRoom(String guestName, int roomNumber, int nights) {
        Room room = findRoom(roomNumber);
        if (room == null || room.isBooked() || nights <= 0) {
            return null;
        }
        room.setBooked(true);
        double totalCost = room.getNightlyRate() * nights;
        String id = "RES" + String.format("%04d", nextReservationNumber++);
        Reservation reservation = new Reservation(id, guestName, roomNumber, room.getCategory(), nights, totalCost);
        reservations.add(reservation);
        return reservation;
    }

    /** Cancels a reservation by ID and frees up its room. Returns true if successful. */
    public boolean cancelReservation(String reservationId) {
        for (Reservation r : reservations) {
            if (r.getReservationId().equalsIgnoreCase(reservationId)) {
                Room room = findRoom(r.getRoomNumber());
                if (room != null) {
                    room.setBooked(false);
                }
                reservations.remove(r);
                return true;
            }
        }
        return false;
    }

    public Reservation findReservation(String reservationId) {
        for (Reservation r : reservations) {
            if (r.getReservationId().equalsIgnoreCase(reservationId)) {
                return r;
            }
        }
        return null;
    }

    /** Simulates processing a payment for a reservation. */
    public String processPayment(String reservationId) {
        Reservation r = findReservation(reservationId);
        if (r == null) {
            return "Reservation not found.";
        }
        if (r.isPaid()) {
            return "This reservation is already paid.";
        }
        r.markPaid();
        return String.format("Payment of $%.2f received for reservation %s. Thank you!",
                r.getTotalCost(), r.getReservationId());
    }

    public void restoreState(List<Room> savedRooms, List<Reservation> savedReservations, int nextResNum) {
        for (Room saved : savedRooms) {
            Room room = findRoom(saved.getRoomNumber());
            if (room != null) {
                room.setBooked(saved.isBooked());
            }
        }
        reservations.clear();
        reservations.addAll(savedReservations);
        this.nextReservationNumber = nextResNum;
    }

    public int getNextReservationNumber() {
        return nextReservationNumber;
    }
}

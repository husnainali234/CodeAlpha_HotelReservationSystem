/**
 * Represents a single hotel room: its number, category, nightly
 * rate, and whether it is currently booked.
 */
public class Room {

    public enum Category {
        STANDARD(80.0),
        DELUXE(140.0),
        SUITE(250.0);

        private final double baseRate;

        Category(double baseRate) {
            this.baseRate = baseRate;
        }

        public double getBaseRate() {
            return baseRate;
        }
    }

    private final int roomNumber;
    private final Category category;
    private boolean booked;

    public Room(int roomNumber, Category category) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.booked = false;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }

    public double getNightlyRate() {
        return category.getBaseRate();
    }

    @Override
    public String toString() {
        return String.format("Room %-4d %-10s $%-8.2f/night  [%s]",
                roomNumber, category, getNightlyRate(), booked ? "BOOKED" : "AVAILABLE");
    }
}

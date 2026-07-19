import java.util.List;
import java.util.Scanner;

/**
 * CodeAlpha Java Internship - Task 4
 * Hotel Reservation System (console-based)
 *
 * Lets users search rooms by category, book and cancel reservations,
 * simulate payment, and view booking details. Room/reservation state
 * is persisted to hotel_data.txt between runs.
 */
public class Main {

    private static final String DATA_FILE = "hotel_data.txt";
    private static final Scanner scanner = new Scanner(System.in);
    private static final Hotel hotel = new Hotel();
    private static final HotelStorage storage = new HotelStorage(DATA_FILE);

    public static void main(String[] args) {
        storage.loadInto(hotel);
        System.out.println("=== Hotel Reservation System ===");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> searchRooms();
                case "2" -> bookRoom();
                case "3" -> cancelReservation();
                case "4" -> viewAllReservations();
                case "5" -> processPayment();
                case "6" -> {
                    storage.save(hotel);
                    System.out.println("Data saved. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice, please try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n1. Search Available Rooms");
        System.out.println("2. Book a Room");
        System.out.println("3. Cancel a Reservation");
        System.out.println("4. View All Reservations");
        System.out.println("5. Process Payment");
        System.out.println("6. Save & Exit");
        System.out.print("Choose an option: ");
    }

    private static void searchRooms() {
        Room.Category category = promptCategoryOrAny();
        List<Room> available = hotel.searchAvailableRooms(category);
        if (available.isEmpty()) {
            System.out.println("No available rooms found for that category.");
            return;
        }
        System.out.println("\n--- Available Rooms ---");
        for (Room r : available) {
            System.out.println(r);
        }
    }

    private static void bookRoom() {
        System.out.print("Enter guest name: ");
        String guest = scanner.nextLine().trim();
        if (guest.isEmpty()) {
            System.out.println("Guest name cannot be empty.");
            return;
        }
        System.out.print("Enter room number to book: ");
        int roomNumber = readInt();
        if (roomNumber < 0) return;

        Room room = hotel.findRoom(roomNumber);
        if (room == null) {
            System.out.println("No such room exists.");
            return;
        }
        if (room.isBooked()) {
            System.out.println("That room is already booked.");
            return;
        }
        System.out.print("Enter number of nights: ");
        int nights = readInt();
        if (nights <= 0) {
            System.out.println("Nights must be a positive number.");
            return;
        }

        Reservation reservation = hotel.bookRoom(guest, roomNumber, nights);
        if (reservation != null) {
            System.out.println("Booking confirmed!");
            System.out.println(reservation);
        } else {
            System.out.println("Booking failed. Room may no longer be available.");
        }
    }

    private static void cancelReservation() {
        System.out.print("Enter reservation ID to cancel (e.g. RES0001): ");
        String id = scanner.nextLine().trim();
        if (hotel.cancelReservation(id)) {
            System.out.println("Reservation cancelled and room released.");
        } else {
            System.out.println("No reservation found with that ID.");
        }
    }

    private static void viewAllReservations() {
        List<Reservation> reservations = hotel.getReservations();
        if (reservations.isEmpty()) {
            System.out.println("No reservations yet.");
            return;
        }
        System.out.println("\n--- All Reservations ---");
        for (Reservation r : reservations) {
            System.out.println(r);
        }
    }

    private static void processPayment() {
        System.out.print("Enter reservation ID to pay for: ");
        String id = scanner.nextLine().trim();
        System.out.println(hotel.processPayment(id));
    }

    private static Room.Category promptCategoryOrAny() {
        System.out.println("Filter by category: 1) Standard  2) Deluxe  3) Suite  4) Any");
        System.out.print("Choose an option: ");
        String choice = scanner.nextLine().trim();
        return switch (choice) {
            case "1" -> Room.Category.STANDARD;
            case "2" -> Room.Category.DELUXE;
            case "3" -> Room.Category.SUITE;
            default -> null;
        };
    }

    private static int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid whole number.");
            return -1;
        }
    }
}

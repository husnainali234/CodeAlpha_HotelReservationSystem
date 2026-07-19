import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Persists room booking status and reservation records to a text
 * file so hotel state survives between program runs.
 *
 * File format:
 *   Line 1          -> NEXT,<nextReservationNumber>
 *   Following lines -> ROOM,<roomNumber>,<booked true/false>
 *   Following lines -> RES,<reservation csv>
 */
public class HotelStorage {

    private final String filePath;

    public HotelStorage(String filePath) {
        this.filePath = filePath;
    }

    public void save(Hotel hotel) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("NEXT," + hotel.getNextReservationNumber());
            writer.newLine();
            for (Room r : hotel.getRooms()) {
                writer.write("ROOM," + r.getRoomNumber() + "," + r.isBooked());
                writer.newLine();
            }
            for (Reservation res : hotel.getReservations()) {
                writer.write("RES," + res.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving hotel data: " + e.getMessage());
        }
    }

    public void loadInto(Hotel hotel) {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            return;
        }
        List<Room> savedRooms = new ArrayList<>();
        List<Reservation> savedReservations = new ArrayList<>();
        int nextResNum = 1;

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",", 2);
                switch (parts[0]) {
                    case "NEXT" -> nextResNum = Integer.parseInt(parts[1]);
                    case "ROOM" -> {
                        String[] rp = parts[1].split(",");
                        Room room = new Room(Integer.parseInt(rp[0]), Room.Category.STANDARD);
                        room.setBooked(Boolean.parseBoolean(rp[1]));
                        savedRooms.add(room);
                    }
                    case "RES" -> savedReservations.add(Reservation.fromCsv(parts[1]));
                    default -> { /* ignore */ }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading hotel data: " + e.getMessage());
            return;
        }
        hotel.restoreState(savedRooms, savedReservations, nextResNum);
    }
}

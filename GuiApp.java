import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * CodeAlpha Java Internship - Task 4
 * Hotel Reservation System (Swing GUI)
 *
 * A graphical front-end over the same Hotel / Room / Reservation /
 * HotelStorage classes used by the console version (Main.java). Run
 * this class instead of Main to use the app with a window instead of
 * the terminal.
 */
public class GuiApp extends JFrame {

    private static final String DATA_FILE = "hotel_data.txt";

    private final Hotel hotel = new Hotel();
    private final HotelStorage storage = new HotelStorage(DATA_FILE);

    private final DefaultTableModel roomsModel;
    private final DefaultTableModel reservationsModel;
    private final JTable roomsTable;
    private final JTable reservationsTable;
    private final JComboBox<String> categoryFilter =
            new JComboBox<>(new String[]{"All Categories", "STANDARD", "DELUXE", "SUITE"});

    private final JTextField guestField = new JTextField(12);
    private final JTextField roomField = new JTextField(5);
    private final JSpinner nightsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 60, 1));
    private final JTextField reservationIdField = new JTextField(8);

    public GuiApp() {
        super("CodeAlpha - Hotel Reservation System");
        storage.loadInto(hotel);

        roomsModel = new DefaultTableModel(new Object[]{"Room No", "Category", "Rate/Night", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        roomsTable = new JTable(roomsModel);
        roomsTable.setRowHeight(22);
        roomsTable.getSelectionModel().addListSelectionListener(e -> onRoomSelected());

        reservationsModel = new DefaultTableModel(
                new Object[]{"Res ID", "Guest", "Room", "Category", "Nights", "Total Cost", "Paid"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        reservationsTable = new JTable(reservationsModel);
        reservationsTable.setRowHeight(22);
        reservationsTable.getSelectionModel().addListSelectionListener(e -> onReservationSelected());

        setLayout(new BorderLayout(10, 10));
        add(buildTopPanel(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Rooms", new JScrollPane(roomsTable));
        tabs.addTab("Reservations", new JScrollPane(reservationsTable));
        add(tabs, BorderLayout.CENTER);

        add(buildActionPanel(), BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { saveAndExit(); }
        });

        setSize(900, 600);
        setLocationRelativeTo(null);

        refreshRooms();
        refreshReservations();
    }

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Filter Rooms"));
        panel.add(new JLabel("Category:"));
        panel.add(categoryFilter);
        categoryFilter.addActionListener(e -> refreshRooms());
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> { refreshRooms(); refreshReservations(); });
        panel.add(refreshBtn);
        return panel;
    }

    private JPanel buildActionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel bookRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bookRow.setBorder(BorderFactory.createTitledBorder("Book a Room (select a room in the Rooms tab)"));
        bookRow.add(new JLabel("Guest Name:"));
        bookRow.add(guestField);
        bookRow.add(new JLabel("Room No:"));
        bookRow.add(roomField);
        bookRow.add(new JLabel("Nights:"));
        bookRow.add(nightsSpinner);
        JButton bookBtn = new JButton("Book Room");
        bookBtn.addActionListener(e -> bookRoom());
        bookRow.add(bookBtn);

        JPanel manageRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        manageRow.setBorder(BorderFactory.createTitledBorder("Manage Reservation (select a row in the Reservations tab)"));
        manageRow.add(new JLabel("Reservation ID:"));
        manageRow.add(reservationIdField);
        JButton payBtn = new JButton("Process Payment");
        payBtn.addActionListener(e -> processPayment());
        JButton cancelBtn = new JButton("Cancel Reservation");
        cancelBtn.addActionListener(e -> cancelReservation());
        JButton saveBtn = new JButton("Save Data");
        saveBtn.addActionListener(e -> {
            storage.save(hotel);
            JOptionPane.showMessageDialog(this, "Data saved to " + DATA_FILE);
        });
        manageRow.add(payBtn);
        manageRow.add(cancelBtn);
        manageRow.add(saveBtn);

        panel.add(bookRow);
        panel.add(manageRow);
        return panel;
    }

    private void onRoomSelected() {
        int row = roomsTable.getSelectedRow();
        if (row >= 0) {
            roomField.setText(roomsModel.getValueAt(row, 0).toString());
        }
    }

    private void onReservationSelected() {
        int row = reservationsTable.getSelectedRow();
        if (row >= 0) {
            reservationIdField.setText(reservationsModel.getValueAt(row, 0).toString());
        }
    }

    private void bookRoom() {
        String guest = guestField.getText().trim();
        String roomText = roomField.getText().trim();
        if (guest.isEmpty() || roomText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a guest name and select a room.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int roomNumber;
        try {
            roomNumber = Integer.parseInt(roomText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Room number must be numeric.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int nights = (Integer) nightsSpinner.getValue();
        Reservation reservation = hotel.bookRoom(guest, roomNumber, nights);
        if (reservation == null) {
            JOptionPane.showMessageDialog(this, "Booking failed. Room may not exist or is already booked.",
                    "Booking Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Booking confirmed!\n" + reservation,
                "Success", JOptionPane.INFORMATION_MESSAGE);
        guestField.setText("");
        refreshRooms();
        refreshReservations();
    }

    private void processPayment() {
        String id = reservationIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a reservation or enter its ID.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String result = hotel.processPayment(id);
        JOptionPane.showMessageDialog(this, result, "Payment", JOptionPane.INFORMATION_MESSAGE);
        refreshReservations();
    }

    private void cancelReservation() {
        String id = reservationIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a reservation or enter its ID.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (hotel.cancelReservation(id)) {
            JOptionPane.showMessageDialog(this, "Reservation cancelled and room released.");
            reservationIdField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "No reservation found with that ID.",
                    "Not Found", JOptionPane.ERROR_MESSAGE);
        }
        refreshRooms();
        refreshReservations();
    }

    private void refreshRooms() {
        roomsModel.setRowCount(0);
        String filter = (String) categoryFilter.getSelectedItem();
        Room.Category category = null;
        if (filter != null && !filter.equals("All Categories")) {
            category = Room.Category.valueOf(filter);
        }
        for (Room r : hotel.getRooms()) {
            if (category != null && r.getCategory() != category) continue;
            roomsModel.addRow(new Object[]{r.getRoomNumber(), r.getCategory(),
                    String.format("$%.2f", r.getNightlyRate()), r.isBooked() ? "BOOKED" : "AVAILABLE"});
        }
    }

    private void refreshReservations() {
        reservationsModel.setRowCount(0);
        for (Reservation r : hotel.getReservations()) {
            reservationsModel.addRow(new Object[]{r.getReservationId(), r.getGuestName(),
                    r.getRoomNumber(), r.getCategory(), r.getNights(),
                    String.format("$%.2f", r.getTotalCost()), r.isPaid() ? "PAID" : "UNPAID"});
        }
    }

    private void saveAndExit() {
        storage.save(hotel);
        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default look and feel if system L&F is unavailable.
            }
            new GuiApp().setVisible(true);
        });
    }
}

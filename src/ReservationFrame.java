import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class ReservationFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final int ROWS = 5;
    private static final int SEATS_PER_ROW = 6;
    private static final String DATA_FILE = "data/reservations.txt";

    private static final Color AVAILABLE_COLOR = new Color(120, 200, 120);
    private static final Color RESERVED_COLOR = new Color(220, 90, 90);

    private final Seat[][] seats = new Seat[ROWS][SEATS_PER_ROW];
    private final Map<String, Seat> seatLookup = new HashMap<>();

    private final JButton[][] seatButtons = new JButton[ROWS][SEATS_PER_ROW];
    private final JTextField seatField = new JTextField(8);
    private final JTextField searchField = new JTextField(12);
    private final JTextArea summaryArea = new JTextArea(8, 22);

    public ReservationFrame() {
        super("Theater Seat Reservation System");

        initializeSeats();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(buildScreenLabel(), BorderLayout.NORTH);
        add(buildSeatPanel(), BorderLayout.CENTER);
        add(buildControlPanel(), BorderLayout.EAST);
        add(buildLegendPanel(), BorderLayout.SOUTH);

        loadSavedReservations();
        refreshDisplay();

        pack();
        setLocationRelativeTo(null);
    }

    private void initializeSeats() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < SEATS_PER_ROW; col++) {
                int rowNumber = row + 1;
                String seatNumber = rowNumber + String.valueOf((char) ('A' + col));
                String category = categoryForRow(rowNumber);
                Seat seat = new Seat(seatNumber, category, priceForCategory(category));
                seats[row][col] = seat;
                seatLookup.put(seatNumber, seat);
            }
        }
    }

    private String categoryForRow(int rowNumber) {
        if (rowNumber <= 2) {
            return "Premium";
        } else if (rowNumber <= 4) {
            return "Standard";
        } else {
            return "Economy";
        }
    }

    private double priceForCategory(String category) {
        if (category.equals("Premium")) {
            return 25.00;
        } else if (category.equals("Standard")) {
            return 18.00;
        } else {
            return 12.00;
        }
    }

    private Seat findSeat(String seatNumber) {
        if (seatNumber == null) {
            return null;
        }
        return seatLookup.get(seatNumber.trim().toUpperCase());
    }

    private List<Seat> getAllSeats() {
        List<Seat> all = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < SEATS_PER_ROW; col++) {
                all.add(seats[row][col]);
            }
        }
        return all;
    }

    private List<Seat> searchSeats(String query) {
        List<Seat> matches = new ArrayList<>();
        String q = query.trim().toLowerCase();
        for (Seat seat : getAllSeats()) {
            boolean numberMatch = seat.getSeatNumber().toLowerCase().equals(q);
            boolean nameMatch = seat.isReserved() && seat.getCustomerName().toLowerCase().contains(q);
            if (numberMatch || nameMatch) {
                matches.add(seat);
            }
        }
        return matches;
    }

    private String buildSummaryText() {
        int total = 0, reserved = 0, premium = 0, standard = 0, economy = 0;
        double revenue = 0;

        for (Seat seat : getAllSeats()) {
            total++;
            if (seat.isReserved()) {
                reserved++;
                revenue += seat.getPrice();
                if (seat.getCategory().equals("Premium")) {
                    premium++;
                } else if (seat.getCategory().equals("Standard")) {
                    standard++;
                } else {
                    economy++;
                }
            }
        }

        return "Total seats:        " + total + "\n"
                + "Reserved seats:     " + reserved + "\n"
                + "Available seats:    " + (total - reserved) + "\n"
                + String.format("Total revenue:      $%.2f%n", revenue)
                + "Premium reserved:   " + premium + "\n"
                + "Standard reserved:  " + standard + "\n"
                + "Economy reserved:   " + economy;
    }

    private JLabel buildScreenLabel() {
        JLabel screen = new JLabel("S C R E E N", SwingConstants.CENTER);
        screen.setOpaque(true);
        screen.setBackground(Color.DARK_GRAY);
        screen.setForeground(Color.WHITE);
        screen.setFont(new Font("SansSerif", Font.BOLD, 16));
        screen.setPreferredSize(new Dimension(500, 36));
        return screen;
    }

    private JPanel buildSeatPanel() {
        JPanel panel = new JPanel(new GridLayout(ROWS, SEATS_PER_ROW, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < SEATS_PER_ROW; col++) {
                Seat seat = seats[row][col];
                JButton button = new JButton();
                button.setOpaque(true);
                button.setFocusPainted(false);
                button.setPreferredSize(new Dimension(80, 60));
                button.addActionListener(e -> handleSeatClick(seat));
                seatButtons[row][col] = button;
                panel.add(button);
            }
        }
        return panel;
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));

        panel.add(new JLabel("Seat number (e.g. 2C):"));
        panel.add(seatField);

        JButton reserveButton = new JButton("Reserve Seat");
        reserveButton.addActionListener(e -> handleReserve());
        JButton cancelButton = new JButton("Cancel Reservation");
        cancelButton.addActionListener(e -> handleCancel());
        panel.add(Box.createVerticalStrut(6));
        panel.add(reserveButton);
        panel.add(Box.createVerticalStrut(4));
        panel.add(cancelButton);

        panel.add(Box.createVerticalStrut(18));
        panel.add(new JLabel("Search (seat # or name):"));
        panel.add(searchField);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> handleSearch());
        searchField.addActionListener(e -> handleSearch());
        panel.add(Box.createVerticalStrut(6));
        panel.add(searchButton);

        panel.add(Box.createVerticalStrut(18));
        panel.add(new JLabel("Reservation Summary:"));
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        panel.add(new JScrollPane(summaryArea));
        JButton summaryButton = new JButton("Show Summary Window");
        summaryButton.addActionListener(e -> showSummaryDialog());
        panel.add(Box.createVerticalStrut(6));
        panel.add(summaryButton);

        return panel;
    }

    private JPanel buildLegendPanel() {
        JPanel legend = new JPanel();
        JLabel available = new JLabel("  Available  ", SwingConstants.CENTER);
        available.setOpaque(true);
        available.setBackground(AVAILABLE_COLOR);
        JLabel reserved = new JLabel("  Reserved  ", SwingConstants.CENTER);
        reserved.setOpaque(true);
        reserved.setBackground(RESERVED_COLOR);
        legend.add(available);
        legend.add(reserved);
        legend.add(new JLabel("   Rows 1-2 Premium $25 | Rows 3-4 Standard $18 | Row 5 Economy $12"));
        return legend;
    }

    private void refreshDisplay() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < SEATS_PER_ROW; col++) {
                updateSeatButton(seatButtons[row][col], seats[row][col]);
            }
        }
        summaryArea.setText(buildSummaryText());
    }

    private void updateSeatButton(JButton button, Seat seat) {
        String priceText = String.format(" - $%.2f", seat.getPrice());
        if (seat.isReserved()) {
            button.setBackground(RESERVED_COLOR);
            button.setText("<html><center>" + seat.getSeatNumber() + "<br>Reserved</center></html>");
            button.setToolTipText(seat.getCustomerName() + " - " + seat.getCategory() + priceText);
        } else {
            button.setBackground(AVAILABLE_COLOR);
            button.setText("<html><center>" + seat.getSeatNumber() + "<br>Available</center></html>");
            button.setToolTipText(seat.getCategory() + priceText);
        }
    }

    private void handleSeatClick(Seat seat) {
        seatField.setText(seat.getSeatNumber());
        JOptionPane.showMessageDialog(this, seat.getDetails(),
                "Seat " + seat.getSeatNumber(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleReserve() {
        String seatNumber = seatField.getText().trim();

        Seat seat = findSeat(seatNumber);
        if (seat == null) {
            showError("Seat '" + seatNumber + "' does not exist.\nValid seats are 1A through 5F.");
            return;
        }
        if (seat.isReserved()) {
            showError("Seat " + seat.getSeatNumber() + " is already reserved by "
                    + seat.getCustomerName() + ".");
            return;
        }

        String prompt = String.format("Seat %s - %s - $%.2f%nEnter customer name:",
                seat.getSeatNumber(), seat.getCategory(), seat.getPrice());
        String name = JOptionPane.showInputDialog(this, prompt, "Reserve Seat",
                JOptionPane.QUESTION_MESSAGE);
        if (name == null) {
            return;
        }

        try {
            seat.reserve(name);
        } catch (IllegalArgumentException | IllegalStateException e) {
            showError(e.getMessage());
            return;
        }

        refreshDisplay();
        saveReservations();
        JOptionPane.showMessageDialog(this, "Reserved!\n\n" + seat.getDetails(),
                "Reservation Confirmed", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleCancel() {
        String seatNumber = seatField.getText().trim();

        Seat seat = findSeat(seatNumber);
        if (seat == null) {
            showError("Seat '" + seatNumber + "' does not exist.\nValid seats are 1A through 5F.");
            return;
        }
        if (!seat.isReserved()) {
            showError("Seat " + seat.getSeatNumber() + " is not reserved, so there is nothing to cancel.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Cancel the reservation for " + seat.getCustomerName()
                        + " in seat " + seat.getSeatNumber() + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        seat.cancel();
        refreshDisplay();
        saveReservations();
        JOptionPane.showMessageDialog(this, "Reservation for seat "
                + seat.getSeatNumber() + " was canceled.");
    }

    private void handleSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            showError("Enter a seat number or customer name to search for.");
            return;
        }

        List<Seat> results = searchSeats(query);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No seat or reservation matches \"" + query + "\".",
                    "No Results", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder text = new StringBuilder();
        for (Seat seat : results) {
            text.append(seat.getDetails()).append("\n\n");
        }
        JTextArea area = new JTextArea(text.toString().trim());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(300, 220));
        JOptionPane.showMessageDialog(this, scroll,
                results.size() + " result(s) for \"" + query + "\"",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showSummaryDialog() {
        JOptionPane.showMessageDialog(this, buildSummaryText(),
                "Reservation Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void loadSavedReservations() {
        try {
            List<String> warnings = readReservationFile();
            if (!warnings.isEmpty()) {
                StringBuilder message = new StringBuilder(
                        "Some reservation records could not be loaded and were skipped:\n\n");
                for (String warning : warnings) {
                    message.append("  - ").append(warning).append("\n");
                }
                JOptionPane.showMessageDialog(this, message.toString(),
                        "Data Warning", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IOException e) {
            for (Seat seat : getAllSeats()) {
                if (seat.isReserved()) {
                    seat.cancel();
                }
            }
            showError("Could not read " + DATA_FILE + ":\n" + e.getMessage()
                    + "\n\nStarting with all seats available.");
        }
    }

    private List<String> readReservationFile() throws IOException {
        List<String> warnings = new ArrayList<>();
        Path path = Paths.get(DATA_FILE);

        if (!Files.exists(path)) {
            return warnings;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                try {
                    applyRecord(line);
                } catch (IllegalArgumentException | IllegalStateException e) {
                    warnings.add("Line " + lineNumber + " skipped: " + e.getMessage());
                }
            }
        }
        return warnings;
    }

    private void applyRecord(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("expected 4 fields but found " + parts.length
                    + " (\"" + line + "\")");
        }

        String seatNumber = parts[0].trim();
        String customer = parts[1].trim();
        String category = parts[2].trim();
        String priceText = parts[3].trim();

        Seat seat = findSeat(seatNumber);
        if (seat == null) {
            throw new IllegalArgumentException("unknown seat '" + seatNumber + "'");
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid price '" + priceText + "' for seat " + seatNumber);
        }

        if (!seat.getCategory().equals(category)) {
            throw new IllegalArgumentException("category '" + category + "' does not match seat "
                    + seatNumber + " (" + seat.getCategory() + ")");
        }
        if (Math.abs(seat.getPrice() - price) > 0.001) {
            throw new IllegalArgumentException("price " + priceText + " does not match seat "
                    + seatNumber + " (" + String.format(Locale.US, "%.2f", seat.getPrice()) + ")");
        }

        seat.reserve(customer);
    }

    private void saveReservations() {
        try {
            Path path = Paths.get(DATA_FILE);
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            Path temp = Paths.get(DATA_FILE + ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
                writer.write("# seatNumber|customerName|category|price");
                writer.newLine();
                for (Seat seat : getAllSeats()) {
                    if (seat.isReserved()) {
                        writer.write(String.format(Locale.US, "%s|%s|%s|%.2f",
                                seat.getSeatNumber(), seat.getCustomerName(),
                                seat.getCategory(), seat.getPrice()));
                        writer.newLine();
                    }
                }
            }
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            showError("Your change was made, but could not be saved to " + DATA_FILE
                    + ":\n" + e.getMessage());
        }
    }
}

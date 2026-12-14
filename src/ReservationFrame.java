import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class ReservationFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final int ROWS = 5;
    private static final int SEATS_PER_ROW = 6;

    private static final Color AVAILABLE_COLOR = new Color(120, 200, 120);
    private static final Color RESERVED_COLOR = new Color(220, 90, 90);

    private final Seat[][] seats = new Seat[ROWS][SEATS_PER_ROW];
    private final Map<String, Seat> seatLookup = new HashMap<>();

    private final JButton[][] seatButtons = new JButton[ROWS][SEATS_PER_ROW];

    public ReservationFrame() {
        super("Theater Seat Reservation System");

        initializeSeats();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(buildScreenLabel(), BorderLayout.NORTH);
        add(buildSeatPanel(), BorderLayout.CENTER);
        add(buildLegendPanel(), BorderLayout.SOUTH);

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
        JOptionPane.showMessageDialog(this, seat.getDetails(),
                "Seat " + seat.getSeatNumber(), JOptionPane.INFORMATION_MESSAGE);
    }
}

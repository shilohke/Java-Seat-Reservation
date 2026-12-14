import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {

                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {

                System.err.println("Could not set look and feel: " + e.getMessage());
            }

            new ReservationFrame().setVisible(true);
        });
    }
}

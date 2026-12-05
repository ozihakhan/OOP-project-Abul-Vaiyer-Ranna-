import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point for আবুল ভাইয়ের রান্না. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { /* Use Swing's default look and feel. */ }
            JFrame frame = new JFrame("আবুল ভাইয়ের রান্না");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new GamePanel());
            frame.setSize(1180, 760);
            frame.setMinimumSize(new Dimension(960, 650));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

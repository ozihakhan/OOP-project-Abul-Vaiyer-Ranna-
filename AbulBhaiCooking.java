import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;

/** One-file Java Swing management game: আবুল ভাইয়ের রান্না. */
public class AbulBhaiCooking extends JPanel {
    private static final int MAX_PENDING = 5;
    private static final int PAYMENT_TAKA = 100;
    private static final Color CREAM = new Color(255, 244, 213);
    private static final Color INK = new Color(76, 37, 24);

    /** Menu item data, including its serving key and image. */
    private static class Food {
        final String name;
        final int key;
        final Image image;

        Food(String name, String path, int key) {
            this.name = name;
            this.key = key;
            this.image = load(path);
        }
    }

    /** One customer's food request. */
    private static class Order {
        final Food food;
        final String customerName;
        final Image customerImage;
        final long createdAt = System.currentTimeMillis();
        double x = -120;
        boolean leaving;

        Order(Food food, String customerName, Image customerImage) {
            this.food = food;
            this.customerName = customerName;
            this.customerImage = customerImage;
        }
    }

    private final List<Food> menu = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private final Random random = new Random();
    private final Image startScreen = load("assets/start-screen.jpeg");
    private final Image gameBackground = load("assets/game-background-with-chef.jpeg");
    private final Image moneyImage = load("assets/money-100-taka.jpg");
    private final Image[] customers = {
        prepareCustomer("assets/customer-boy.jpeg"),
        prepareCustomer("assets/customer-girl.jpeg"),
        prepareCustomer("assets/customer-glasses.jpeg")
    };
    private final String[] customerNames = {"রাহাত", "মিম", "সুমি"};
    private final Timer arrivalTimer;
    private final Timer animationTimer;
    private final Font bengaliFont = chooseBengaliFont();
    private int completed;
    private int best;
    private int earnings;
    private boolean started;
    private boolean gameOver;
    private boolean feedbackGood;
    private String feedback = "";
    private long feedbackUntil;
    private Order servingOrder;
    private int chefPhase;
    private double chefX;
    private long servingPauseUntil;




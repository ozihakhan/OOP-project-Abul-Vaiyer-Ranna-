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

//initialize game panel and prepare customer sprites

public AbulBhaiCooking() {
        setFocusable(true);
        menu.add(new Food("চা", "assets/cha.jpeg", 1));
        menu.add(new Food("খিচুড়ি", "assets/khichuri.jpeg", 2));
        menu.add(new Food("চপ", "assets/chop.jpeg", 3));
        menu.add(new Food("চটপটি", "assets/chotpoti.jpeg", 4));
        arrivalTimer = new Timer(3000, event -> addCustomer());
        arrivalTimer.setInitialDelay(1300);
        animationTimer = new Timer(30, event -> animateCustomers());
        installControls();
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent event) {
                if ((!started || gameOver) && containsStartButton(event.getX(), event.getY())) startGame();
                requestFocusInWindow();
            }
        });
    }

    private static Image load(String path) {
        ImageIcon icon = new ImageIcon(path);
        return icon.getIconWidth() > 0 ? icon.getImage() : null;
    }

    private static Font chooseBengaliFont() {
        String[] preferred = {"Nirmala UI", "Noto Sans Bengali", "Vrinda", "Arial Unicode MS"};
        String[] installed = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String candidate : preferred) {
            for (String family : installed) {
                if (candidate.equalsIgnoreCase(family)) return new Font(family, Font.BOLD, 22);
            }
        }
        return new Font(Font.SANS_SERIF, Font.BOLD, 22);
    }

    /** Remove the near-white picture background so customer art can walk over the shop scene. */
    private static Image prepareCustomer(String path) {
        Image original = load(path);
        if (original == null) return null;
        int width = original.getWidth(null);
        int height = original.getHeight(null);
        if (width <= 0 || height <= 0) return original;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.drawImage(original, 0, 0, null);
        graphics.dispose();

        int[] queue = new int[width * height];
        int tail = 0;
        for (int x = 0; x < width; x++) {
            tail = addBackgroundPixel(image, x, 0, width, queue, tail);
            tail = addBackgroundPixel(image, x, height - 1, width, queue, tail);
        }
        for (int y = 1; y < height - 1; y++) {
            tail = addBackgroundPixel(image, 0, y, width, queue, tail);
            tail = addBackgroundPixel(image, width - 1, y, width, queue, tail);
        }
        for (int head = 0; head < tail; head++) {
            int pixel = queue[head];
            int x = pixel % width;
            int y = pixel / width;
            if (x > 0) tail = addBackgroundPixel(image, x - 1, y, width, queue, tail);
            if (x + 1 < width) tail = addBackgroundPixel(image, x + 1, y, width, queue, tail);
            if (y > 0) tail = addBackgroundPixel(image, x, y - 1, width, queue, tail);
            if (y + 1 < height) tail = addBackgroundPixel(image, x, y + 1, width, queue, tail);
        }

        // Rahat's white backdrop is enclosed between his trouser legs, so it
        // does not connect to the image border. Clear that pocket as well.
        if (path.endsWith("customer-boy.jpeg")) {
            tail = addBackgroundPixel(image, width / 2, (int) (height * 0.75), width, queue, 0);
            for (int head = 0; head < tail; head++) {
                int pixel = queue[head];
                int x = pixel % width;
                int y = pixel / width;
                if (x > 0) tail = addBackgroundPixel(image, x - 1, y, width, queue, tail);
                if (x + 1 < width) tail = addBackgroundPixel(image, x + 1, y, width, queue, tail);
                if (y > 0) tail = addBackgroundPixel(image, x, y - 1, width, queue, tail);
                if (y + 1 < height) tail = addBackgroundPixel(image, x, y + 1, width, queue, tail);
            }
        }

        int minX = width, minY = height, maxX = -1, maxY = -1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    minX = Math.min(minX, x); minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x); maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < minX || maxY < minY) return original;
        minX = Math.max(0, minX - 3); minY = Math.max(0, minY - 3);
        maxX = Math.min(width - 1, maxX + 3); maxY = Math.min(height - 1, maxY + 3);
        return image.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

private static int addBackgroundPixel(BufferedImage image, int x, int y, int width, int[] queue, int tail) {
        int color = image.getRGB(x, y);
        int red = (color >>> 16) & 255, green = (color >>> 8) & 255, blue = color & 255;
        if (((color >>> 24) != 0) && red > 200 && green > 200 && blue > 190
                && Math.abs(red - green) < 42 && Math.abs(green - blue) < 42) {
            image.setRGB(x, y, color & 0x00ffffff);
            queue[tail++] = y * width + x;
        }
        return tail;
    }

    private void animateCustomers() {
        for (int i = orders.size() - 1; i >= 0; i--) {
            Order order = orders.get(i);
            if (order.leaving) {
                order.x += 10;
                if (order.x > getWidth() + 40) orders.remove(i);
                continue;
            }
            double targetX = customerTargetX(i);
            if (order.x < targetX) order.x = Math.min(targetX, order.x + 5.5);
        }
        animateChef();
        repaint();
    }

    private double customerTargetX(int index) {
        return getWidth() * (0.10 + 0.135 * index);
    }

    private double chefHomeX() {
        return getWidth() * 0.50;
    }

    private void animateChef() {
        if (servingOrder == null) return;
        int customerIndex = orders.indexOf(servingOrder);
        double home = chefHomeX();
        double target;
        if (chefPhase == 1) {
            target = home + (servingOrder.food.key - 2.5) * getWidth() * 0.035;
        } else if (chefPhase == 2) {
            target = servingOrder.x + getWidth() * 0.045;
        } else if (chefPhase == 3) {
            if (System.currentTimeMillis() >= servingPauseUntil) chefPhase = 4;
            return;
        } else {
            target = home;
        }

        if (moveChefToward(target)) {
            if (chefPhase == 1) chefPhase = 2;
            else if (chefPhase == 2) {
                chefPhase = 3;
                servingPauseUntil = System.currentTimeMillis() + 850;
                feedback = "গ্রাহক টাকা দিচ্ছেন";
                feedbackUntil = servingPauseUntil;
            } else if (chefPhase == 4) finishServing(customerIndex);
        }
    }

    private boolean moveChefToward(double target) {
        double difference = target - chefX;
        final double step = 14.0;
        if (Math.abs(difference) <= step) {
            chefX = target;
            return true;
        }
        chefX += Math.signum(difference) * step;
        return false;
    }

    private void finishServing(int customerIndex) {
        if (servingOrder != null) {
            servingOrder.leaving = true;
            completed++;
            best = Math.max(best, completed);
            earnings += PAYMENT_TAKA;
            feedback = "দারুণ! " + servingOrder.food.name + " পরিবেশন হয়েছে — ১০০ টাকা পেয়েছেন";
            feedbackGood = true;
            feedbackUntil = System.currentTimeMillis() + 1800;
        }
        servingOrder = null;
        chefPhase = 0;
        if (customerIndex < 0) chefX = chefHomeX();
    }

    private int pendingCount() {
        int count = 0;
        for (Order order : orders) if (!order.leaving) count++;
        return count;
    }

    private void installControls() {
        InputMap input = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actions = getActionMap();
        for (int key = 1; key <= 4; key++) {
            final int foodKey = key;
            input.put(KeyStroke.getKeyStroke(KeyEvent.VK_0 + key, 0), "serve" + key);
            input.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0 + key, 0), "serve" + key);
            int[] numpadWithoutNumLock = {
                KeyEvent.VK_END, KeyEvent.VK_DOWN, KeyEvent.VK_PAGE_DOWN, KeyEvent.VK_LEFT
            };
            input.put(KeyStroke.getKeyStroke(numpadWithoutNumLock[key - 1], 0), "serve" + key);
            actions.put("serve" + key, new AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent event) { serve(foodKey); }
            });
        }
        input.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "start");
        input.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "startSpace");
        actions.put("start", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent event) {
                if (!started || gameOver) startGame();
            }
        });
        actions.put("startSpace", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent event) {
                if (!started || gameOver) startGame();
            }
        });
    }

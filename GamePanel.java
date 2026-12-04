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

/** Swing interface, input handling, and game flow for আবুল ভাইয়ের রান্না. */
public class GamePanel extends JPanel {
    private static final int MAX_PENDING = 5;
    private static final int PAYMENT_TAKA = 100;
    private static final Color CREAM = new Color(255, 244, 213);
    private static final Color INK = new Color(76, 37, 24);

    /** Menu item data, including its serving key and image. */


    /** One customer's food request. */


    private final List<Food> menu = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private final Random random = new Random();
    private final Image startScreen = GameAssets.load("assets/start-screen.jpeg");
    private final Image gameBackground = GameAssets.load("assets/game-background-with-chef.jpeg");
    private final Image moneyImage = GameAssets.load("assets/money-100-taka.jpg");
    private final Image[] customers = {
        GameAssets.prepareCustomer("assets/customer-boy.jpeg"),
        GameAssets.prepareCustomer("assets/customer-girl.jpeg"),
        GameAssets.prepareCustomer("assets/customer-glasses.jpeg")
    };
    private final String[] customerNames = {"রাহাত", "মিম", "সুমি"};
    private final Timer arrivalTimer;
    private final Timer animationTimer;
    private final Font bengaliFont = GameAssets.chooseBengaliFont();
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

    public GamePanel() {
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





    /** Remove the near-white picture background so customer art can walk over the shop scene. */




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

    private void startGame() {
        orders.clear();
        completed = 0;
        earnings = 0;
        gameOver = false;
        started = true;
        servingOrder = null;
        chefPhase = 0;
        chefX = chefHomeX();
        feedback = "নতুন অর্ডার এলে ১–৪ চাপুন";
        feedbackGood = true;
        addCustomer();
        arrivalTimer.start();
        animationTimer.start();
        repaint();
    }

    private void addCustomer() {
        if (!started || gameOver) return;
        Food food = menu.get(random.nextInt(menu.size()));
        int customerIndex = random.nextInt(customers.length);
        orders.add(new Order(food, customerNames[customerIndex], customers[customerIndex]));
        if (pendingCount() > MAX_PENDING) {
            gameOver = true;
            arrivalTimer.stop();
            animationTimer.stop();
            feedback = "অর্ডার বেশি জমে গেছে!";
            feedbackGood = false;
        } else {
            feedback = customerNames[customerIndex] + " " + food.name + " অর্ডার করেছে";
            feedbackGood = true;
        }
        feedbackUntil = System.currentTimeMillis() + 2100;
        repaint();
    }

    private void serve(int key) {
        if (!started || gameOver) return;
        if (servingOrder != null) {
            feedback = "আবুল ভাই খাবার পরিবেশন করছেন";
            feedbackGood = true;
            feedbackUntil = System.currentTimeMillis() + 1300;
            repaint();
            return;
        }
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            if (order.leaving) continue;
            if (order.food.key == key) {
                if (order.x < customerTargetX(i) - 1) {
                    feedback = "গ্রাহক আসছেন — একটু অপেক্ষা করুন";
                    feedbackGood = true;
                    feedbackUntil = System.currentTimeMillis() + 1500;
                    repaint();
                    return;
                }
                servingOrder = order;
                chefPhase = 1;
                feedback = "আবুল ভাই খাবার নিতে যাচ্ছেন";
                feedbackGood = true;
                feedbackUntil = System.currentTimeMillis() + 2500;
                repaint();
                return;
            }
        }
        feedback = "এই খাবারের অর্ডার নেই";
        feedbackGood = false;
        feedbackUntil = System.currentTimeMillis() + 1500;
        repaint();
    }

    private boolean containsStartButton(int x, int y) {
        int width = Math.min(260, getWidth() / 3);
        int buttonY = gameOver ? getHeight() / 2 + 61 : (int) (getHeight() * 0.83);
        return x >= (getWidth() - width) / 2 && x <= (getWidth() + width) / 2
                && y >= buttonY && y <= buttonY + 68;
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (!started || gameOver) paintTitle(g); else paintGame(g);
        g.dispose();
    }

    private void paintTitle(Graphics2D g) {
        paintBackground(g, gameOver ? gameBackground : startScreen);
        if (gameOver) {
            int panelWidth = Math.min(620, getWidth() - 48);
            int panelX = (getWidth() - panelWidth) / 2;
            int panelY = getHeight() / 2 - 90;
            g.setColor(new Color(48, 23, 15, 205));
            g.fillRoundRect(panelX, panelY, panelWidth, 245, 32, 32);
            g.setColor(new Color(249, 190, 78));
            g.setStroke(new BasicStroke(3));
            g.drawRoundRect(panelX + 7, panelY + 7, panelWidth - 14, 231, 28, 28);
            g.setFont(font(24));
            drawCentered(g, "খেলা শেষ! পরিবেশন করেছেন " + completed + "টি অর্ডার", getWidth() / 2, panelY + 65, CREAM);
            g.setFont(font(17));
            drawCentered(g, "সেরা স্কোর: " + best, getWidth() / 2, panelY + 100, new Color(255, 219, 150));
            drawCentered(g, "মোট আয়: " + earnings + " টাকা", getWidth() / 2, panelY + 130, new Color(255, 219, 150));
            paintButton(g, "আবার খেলুন", panelY + 151);
        } else {
            paintButton(g, "খেলা শুরু", (int) (getHeight() * 0.83));
        }
    }

    private void paintGame(Graphics2D g) {
        paintBackground(g, gameBackground);
        paintCustomers(g);
        paintScore(g);
        paintServingFood(g);
        paintPayment(g);
        paintMenu(g);
    }

    private void paintScore(Graphics2D g) {
        g.setFont(font(15));
        g.setColor(new Color(55, 26, 16, 225));
        g.fillRoundRect(getWidth() - 270, 14, 252, 84, 16, 16);
        g.setColor(CREAM);
        g.drawString("বাকি: " + pendingCount() + " / " + MAX_PENDING, getWidth() - 252, 36);
        g.drawString("সম্পন্ন: " + completed + "   সেরা: " + best, getWidth() - 252, 59);
        g.drawString("আয়: " + earnings + " টাকা", getWidth() - 252, 82);
        if (!feedback.isEmpty() && System.currentTimeMillis() < feedbackUntil) {
            g.setFont(font(12));
            g.drawString(feedback, getWidth() - 252, 94);
        }
    }

    private void paintCustomers(Graphics2D g) {
        long now = System.currentTimeMillis();
        int chefHeight = Math.min(228, (int) (getHeight() * 0.29));
        int characterHeight = Math.max(100, chefHeight - 22);
        int groundY = getHeight() - 155;
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            int x = (int) order.x;
            int bob = !order.leaving && order.x < customerTargetX(i) ? (int) (Math.sin(now / 75.0) * 4) : 0;
            int imageWidth = order.customerImage == null ? characterHeight / 2 :
                    (int) (characterHeight * order.customerImage.getWidth(null) / (double) order.customerImage.getHeight(null));
            int imageY = groundY - characterHeight + bob;

            g.setColor(new Color(30, 17, 12, 80));
            g.fillOval(x + 5, groundY - 4, Math.max(20, imageWidth - 10), 12);
            if (order.customerImage != null) {
                g.drawImage(order.customerImage, x, imageY, imageWidth, characterHeight, this);
            } else {
                paintFallbackCustomer(g, x, imageY, imageWidth, characterHeight);
            }

            if (order.leaving) continue;
            String label = order.food.key + ". " + order.food.name;
            g.setFont(font(15));
            FontMetrics metrics = g.getFontMetrics();
            int bubbleWidth = Math.max(94, metrics.stringWidth(label) + 24);
            int bubbleX = x + imageWidth / 2 - bubbleWidth / 2;
            int bubbleY = imageY - 49;
            g.setColor(new Color(255, 250, 231, 242));
            g.fillRoundRect(bubbleX, bubbleY, bubbleWidth, 35, 14, 14);
            g.setColor(new Color(125, 65, 34));
            g.setStroke(new BasicStroke(2));
            g.drawRoundRect(bubbleX, bubbleY, bubbleWidth, 35, 14, 14);
            g.setColor(INK);
            g.drawString(label, x + imageWidth / 2 - metrics.stringWidth(label) / 2, bubbleY + 23);
        }
    }

    private void paintFallbackCustomer(Graphics2D g, int x, int y, int width, int height) {
        g.setColor(new Color(252, 223, 177));
        g.fillOval(x + width / 4, y, width / 2, width / 2);
        g.setColor(new Color(62, 46, 40));
        g.fillRoundRect(x + width / 5, y + height / 3, width * 3 / 5, height * 2 / 3, 20, 20);
    }

    /** Animate the selected dish from Abul's counter to the waiting customer. */
    private void paintServingFood(Graphics2D g) {
        if (servingOrder == null || chefPhase < 1 || chefPhase > 2 || servingOrder.food.image == null) return;
        int size = Math.max(34, getHeight() / 18);
        int x = (int) chefX - size / 2;
        int y = chefPhase == 1 ? (int) (getHeight() * 0.50) : (int) (getHeight() * 0.61);
        g.setColor(new Color(255, 249, 229, 224));
        g.fillRoundRect(x - 4, y - 4, size + 8, size + 8, 12, 12);
        g.drawImage(servingOrder.food.image, x, y, size, size, this);
    }

    /** The customer passes the supplied 100-taka note to Abul before walking away. */
    private void paintPayment(Graphics2D g) {
        if (servingOrder == null || chefPhase != 3 || moneyImage == null) return;
        long duration = 850;
        double progress = 1.0 - (servingPauseUntil - System.currentTimeMillis()) / (double) duration;
        progress = Math.max(0.0, Math.min(1.0, progress));
        progress = progress * progress * (3.0 - 2.0 * progress);
        int noteWidth = Math.min(112, getWidth() / 8);
        int noteHeight = Math.max(42, noteWidth * moneyImage.getHeight(this) / moneyImage.getWidth(this));
        double startX = servingOrder.x + 35;
        double endX = chefHomeX();
        double startY = getHeight() * 0.65;
        double endY = getHeight() * 0.50;
        int x = (int) (startX + (endX - startX) * progress - noteWidth / 2.0);
        int y = (int) (startY + (endY - startY) * progress - noteHeight / 2.0);
        g.setColor(new Color(255, 249, 229, 230));
        g.fillRoundRect(x - 4, y - 4, noteWidth + 8, noteHeight + 8, 12, 12);
        g.drawImage(moneyImage, x, y, noteWidth, noteHeight, this);
    }

    private void paintMenu(Graphics2D g) {
        int width = Math.min(getWidth() - 40, 900);
        int x0 = (getWidth() - width) / 2;
        int y = getHeight() - 143;
        int panelHeight = 132;
        g.setColor(new Color(58, 27, 16, 220));
        g.fillRoundRect(x0, y, width, panelHeight, 18, 18);
        g.setColor(new Color(241, 178, 70));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x0, y, width, panelHeight, 18, 18);
        int itemWidth = width / menu.size();
        for (int i = 0; i < menu.size(); i++) {
            Food food = menu.get(i);
            int itemX = x0 + i * itemWidth;
            g.setColor(new Color(255, 244, 213));
            g.fillRoundRect(itemX + 7, y + 9, itemWidth - 14, panelHeight - 18, 13, 13);
            if (food.image != null) drawCover(g, food.image, itemX + 12, y + 15, 73, 72);
            g.setColor(INK);
            g.setFont(font(16));
            g.drawString(food.key + "/Num" + food.key + ". " + food.name, itemX + 91, y + 47);
            g.setFont(font(13));
            g.drawString("এই খাবার পরিবেশন", itemX + 91, y + 72);
        }
    }

    private void paintBackground(Graphics2D g) {
        paintBackground(g, gameBackground);
    }

    private void paintBackground(Graphics2D g, Image image) {
        if (image != null) drawCover(g, image, 0, 0, getWidth(), getHeight());
        else {
            g.setPaint(new GradientPaint(0, 0, new Color(163, 83, 38), 0, getHeight(), new Color(73, 34, 20)));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(new Color(212, 149, 78, 100));
            for (int x = 0; x < getWidth(); x += 80) g.fillRect(x, getHeight() / 2, 8, getHeight() / 2);
        }
    }

    private void paintButton(Graphics2D g, String label, int y) {
        int width = Math.min(260, getWidth() / 3);
        int x = (getWidth() - width) / 2;
        g.setPaint(new GradientPaint(x, y, new Color(255, 207, 92), x, y + 68, new Color(211, 111, 38)));
        g.fillRoundRect(x, y, width, 62, 24, 24);
        g.setColor(new Color(255, 239, 178));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(x, y, width, 62, 24, 24);
        g.setFont(font(24));
        drawCentered(g, label, getWidth() / 2, y + 41, Color.WHITE);
    }

    private Font font(int size) { return bengaliFont.deriveFont((float) size); }

    private void drawCentered(Graphics2D g, String text, int centerX, int baselineY, Color color) {
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(color);
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baselineY);
    }

    private void drawCover(Graphics2D g, Image image, int x, int y, int width, int height) {
        int imageWidth = image.getWidth(this);
        int imageHeight = image.getHeight(this);
        if (imageWidth <= 0 || imageHeight <= 0) return;
        double scale = Math.max(width / (double) imageWidth, height / (double) imageHeight);
        int scaledWidth = (int) (imageWidth * scale);
        int scaledHeight = (int) (imageHeight * scale);
        java.awt.Shape oldClip = g.getClip();
        g.clip(new java.awt.geom.RoundRectangle2D.Float(x, y, width, height, 15, 15));
        g.drawImage(image, x + (width - scaledWidth) / 2, y + (height - scaledHeight) / 2,
                scaledWidth, scaledHeight, this);
        g.setClip(oldClip);
    }


}
